package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CloudUiState
import com.example.data.remote.UserAccount
import com.example.data.remote.UserDataRecord
import com.example.data.repository.RecentLoginRequiredException
import com.example.data.repository.WearlyAccountRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WearlyAccountViewModel(
    private val accountRepository: WearlyAccountRepository,
    private val currentUserId: String
) : ViewModel() {

    val accountState: StateFlow<CloudUiState<UserAccount?>> = accountRepository
        .observeUserAccount(currentUserId)
        .map<UserAccount?, CloudUiState<UserAccount?>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing account", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to load account status"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudUiState.Loading
        )

    val dataRecordsState: StateFlow<CloudUiState<List<UserDataRecord>>> = accountRepository
        .observeDataRecords(currentUserId)
        .map<List<UserDataRecord>, CloudUiState<List<UserDataRecord>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing cloud records", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to load cloud sync records"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudUiState.Loading
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun ensureInitialized(
        displayName: String,
        email: String?,
        photoUrl: String?,
        wardrobeCount: Int,
        outfitCount: Int,
        githubBaseUrl: String
    ) {
        viewModelScope.launch {
            accountRepository.ensureUserAccountInitialized(
                displayName = displayName,
                email = email,
                photoUrl = photoUrl,
                wardrobeCount = wardrobeCount,
                outfitCount = outfitCount,
                githubBaseUrl = githubBaseUrl
            )
        }
    }

    fun syncSummary(
        itemCount: Int,
        outfitCount: Int,
        githubBaseUrl: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = accountRepository.syncWardrobeSummary(itemCount, outfitCount, githubBaseUrl)
            _isBusy.value = false
            onComplete(result)
        }
    }

    fun deleteDataOnly(
        deleteLocalData: suspend () -> Unit,
        onComplete: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val cloudResult = accountRepository.deleteCloudUserDataOnly()
            deleteLocalData()
            _isBusy.value = false
            onComplete(cloudResult)
        }
    }

    fun deleteAccountPermanently(
        deleteLocalData: suspend () -> Unit,
        onReauthRequired: () -> Unit,
        onComplete: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            deleteLocalData()
            val result = accountRepository.deleteCloudAccountAndData()
            _isBusy.value = false
            if (result.exceptionOrNull() is RecentLoginRequiredException) {
                onReauthRequired()
            } else {
                onComplete(result)
            }
        }
    }

    private companion object {
        const val TAG = "WearlyAccountVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
