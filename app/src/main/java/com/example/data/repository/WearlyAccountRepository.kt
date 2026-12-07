package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.remote.OperationType
import com.example.data.remote.UserAccount
import com.example.data.remote.UserDataRecord
import com.example.data.remote.handleFirestoreError
import com.example.util.WearlyLegalConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class RecentLoginRequiredException : Exception("Recent Google Sign-In required to delete account.")

class WearlyAccountRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserAccount::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeDataRecords(userId: String): Flow<List<UserDataRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid/data_records"
        emitAll(
            db.collection("users").document(uid).collection("data_records")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserDataRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserAccountInitialized(
        displayName: String,
        email: String?,
        photoUrl: String?,
        wardrobeCount: Int,
        outfitCount: Int,
        githubBaseUrl: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        var docPath = "users/unauthenticated"
        try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            docPath = userDocRef.path

            val safeName = displayName.trim().ifBlank { "Wearly Member" }.take(120)
            val safeEmail = email?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            val safePhoto = photoUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
            val safeGithub = githubBaseUrl.trim().takeIf { it.isNotEmpty() }?.take(300)
            val safeItems = wardrobeCount.coerceIn(0, 100000)
            val safeOutfits = outfitCount.coerceIn(0, 100000)

            val existingSnapshot = userDocRef.get().await()
            if (!existingSnapshot.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "acceptedPrivacyVersion" to WearlyLegalConfig.PRIVACY_VERSION,
                    "acceptedTermsVersion" to WearlyLegalConfig.TERMS_VERSION,
                    "wardrobeItemCount" to safeItems,
                    "outfitCount" to safeOutfits,
                    "githubLegalBaseUrl" to safeGithub,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                userDocRef.set(createPayload).await()

                val consentRef = userDocRef.collection("data_records").document("legal_consent")
                val consentPayload = mapOf(
                    "userId" to uid,
                    "recordType" to "LEGAL_CONSENT",
                    "title" to "Privacy Policy & Terms v${WearlyLegalConfig.PRIVACY_VERSION} Accepted",
                    "itemCount" to safeItems,
                    "outfitCount" to safeOutfits,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                consentRef.set(consentPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "wardrobeItemCount" to safeItems,
                    "outfitCount" to safeOutfits,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeEmail != null) updatePayload["email"] = safeEmail
                if (safePhoto != null) updatePayload["photoUrl"] = safePhoto
                if (safeGithub != null) updatePayload["githubLegalBaseUrl"] = safeGithub
                userDocRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncWardrobeSummary(
        itemCount: Int,
        outfitCount: Int,
        githubBaseUrl: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        var docPath = "users/unauthenticated"
        try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            docPath = userDocRef.path

            val safeItems = itemCount.coerceIn(0, 100000)
            val safeOutfits = outfitCount.coerceIn(0, 100000)
            val safeGithub = githubBaseUrl.trim().takeIf { it.isNotEmpty() }?.take(300)

            val updatePayload = mutableMapOf<String, Any>(
                "wardrobeItemCount" to safeItems,
                "outfitCount" to safeOutfits,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeGithub != null) {
                updatePayload["githubLegalBaseUrl"] = safeGithub
            }
            userDocRef.update(updatePayload).await()

            val summaryRef = userDocRef.collection("data_records").document("wardrobe_summary")
            val summarySnap = summaryRef.get().await()
            if (!summarySnap.exists()) {
                summaryRef.set(
                    mapOf(
                        "userId" to uid,
                        "recordType" to "WARDROBE_SUMMARY",
                        "title" to "Wardrobe & Outfit Summary",
                        "itemCount" to safeItems,
                        "outfitCount" to safeOutfits,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                summaryRef.update(
                    mapOf(
                        "itemCount" to safeItems,
                        "outfitCount" to safeOutfits,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudUserDataOnly(): Result<Unit> = withContext(Dispatchers.IO) {
        var docPath = "users/unauthenticated/data_records"
        try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            val recordsCollection = userDocRef.collection("data_records")
            docPath = recordsCollection.path

            val snapshot = recordsCollection.get().await()
            if (!snapshot.isEmpty) {
                val batch = db.batch()
                snapshot.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            val userSnap = userDocRef.get().await()
            if (userSnap.exists()) {
                userDocRef.update(
                    mapOf(
                        "wardrobeItemCount" to 0,
                        "outfitCount" to 0,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudAccountAndData(): Result<Unit> = withContext(Dispatchers.IO) {
        var docPath = "users/unauthenticated"
        try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in before deleting account.")
            val uid = user.uid
            val userDocRef = db.collection("users").document(uid)
            val recordsCollection = userDocRef.collection("data_records")
            docPath = userDocRef.path

            val recordsSnapshot = recordsCollection.get().await()
            if (!recordsSnapshot.isEmpty) {
                val batch = db.batch()
                recordsSnapshot.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            val userSnapshot = userDocRef.get().await()
            if (userSnapshot.exists()) {
                userDocRef.delete().await()
            }

            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(RecentLoginRequiredException())
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
