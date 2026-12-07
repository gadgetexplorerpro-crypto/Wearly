package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WearlyDao {

    // ==================== CLOTHING ITEMS ====================
    @Query("SELECT * FROM clothing_items ORDER BY dateAdded DESC")
    fun observeAllClothingItems(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items ORDER BY dateAdded DESC")
    suspend fun getAllClothingItemsOnce(): List<ClothingItem>

    @Query("SELECT * FROM clothing_items WHERE id = :id LIMIT 1")
    suspend fun getClothingItemById(id: Long): ClothingItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClothingItem(item: ClothingItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClothingItems(items: List<ClothingItem>): List<Long>

    @Update
    suspend fun updateClothingItem(item: ClothingItem)

    @Delete
    suspend fun deleteClothingItem(item: ClothingItem)

    @Query("DELETE FROM clothing_items WHERE id = :id")
    suspend fun deleteClothingItemById(id: Long)

    // ==================== OUTFITS & OUTFIT ITEMS ====================
    @Query("SELECT * FROM outfits ORDER BY dateCreated DESC")
    fun observeAllOutfits(): Flow<List<Outfit>>

    @Query("SELECT * FROM outfits ORDER BY dateCreated DESC")
    suspend fun getAllOutfitsOnce(): List<Outfit>

    @Query("SELECT * FROM outfits WHERE id = :id LIMIT 1")
    suspend fun getOutfitById(id: Long): Outfit?

    @Query("SELECT * FROM outfit_items ORDER BY displayOrder ASC")
    fun observeAllOutfitItems(): Flow<List<OutfitItem>>

    @Query("SELECT * FROM outfit_items ORDER BY displayOrder ASC")
    suspend fun getAllOutfitItemsOnce(): List<OutfitItem>

    @Query("SELECT * FROM outfit_items WHERE outfitId = :outfitId ORDER BY displayOrder ASC")
    suspend fun getOutfitItemsForOutfit(outfitId: Long): List<OutfitItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: Outfit): Long

    @Update
    suspend fun updateOutfit(outfit: Outfit)

    @Query("DELETE FROM outfits WHERE id = :outfitId")
    suspend fun deleteOutfitById(outfitId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfitItems(items: List<OutfitItem>)

    @Query("DELETE FROM outfit_items WHERE outfitId = :outfitId")
    suspend fun deleteOutfitItemsForOutfit(outfitId: Long)

    @Transaction
    suspend fun saveOutfitWithItems(outfit: Outfit, items: List<Pair<Long, String>>): Long {
        val savedId = if (outfit.id == 0L) {
            insertOutfit(outfit)
        } else {
            updateOutfit(outfit)
            deleteOutfitItemsForOutfit(outfit.id)
            outfit.id
        }
        val mapped = items.mapIndexed { index, (clothingId, role) ->
            OutfitItem(
                outfitId = savedId,
                clothingItemId = clothingId,
                slotRole = role,
                displayOrder = index
            )
        }
        insertOutfitItems(mapped)
        return savedId
    }

    // ==================== OUTFIT SCHEDULES ====================
    @Query("SELECT * FROM outfit_schedules ORDER BY dateIso ASC")
    fun observeAllSchedules(): Flow<List<OutfitSchedule>>

    @Query("SELECT * FROM outfit_schedules ORDER BY dateIso ASC")
    suspend fun getAllSchedulesOnce(): List<OutfitSchedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: OutfitSchedule): Long

    @Update
    suspend fun updateSchedule(schedule: OutfitSchedule)

    @Query("DELETE FROM outfit_schedules WHERE id = :scheduleId")
    suspend fun deleteScheduleById(scheduleId: Long)

    // ==================== WEAR HISTORY ====================
    @Query("SELECT * FROM wear_history ORDER BY dateIso DESC, timestamp DESC")
    fun observeAllWearHistory(): Flow<List<WearHistory>>

    @Query("SELECT * FROM wear_history ORDER BY dateIso DESC, timestamp DESC")
    suspend fun getAllWearHistoryOnce(): List<WearHistory>

    @Query("SELECT * FROM wear_history WHERE dateIso = :dateIso AND outfitId = :outfitId LIMIT 1")
    suspend fun findOutfitWearRecordOnDate(dateIso: String, outfitId: Long): WearHistory?

    @Query("SELECT * FROM wear_history WHERE dateIso = :dateIso AND clothingItemId = :clothingItemId AND outfitId IS NULL LIMIT 1")
    suspend fun findSingleItemWearRecordOnDate(dateIso: String, clothingItemId: Long): WearHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWearHistory(record: WearHistory): Long

    @Query("DELETE FROM wear_history WHERE id = :id")
    suspend fun deleteWearHistoryById(id: Long)

    @Transaction
    suspend fun recordOutfitWornTransaction(outfitId: Long, dateIso: String, notes: String): Boolean {
        // Prevent accidental duplicate wear records for the same outfit on the same date
        val existing = findOutfitWearRecordOnDate(dateIso, outfitId)
        if (existing != null) return false

        val outfit = getOutfitById(outfitId) ?: return false
        val updatedOutfit = outfit.copy(
            wearCount = outfit.wearCount + 1,
            lastWornDate = if (outfit.lastWornDate == null || dateIso >= outfit.lastWornDate) dateIso else outfit.lastWornDate
        )
        updateOutfit(updatedOutfit)

        insertWearHistory(
            WearHistory(
                dateIso = dateIso,
                outfitId = outfitId,
                clothingItemId = null,
                title = outfit.title,
                occasion = outfit.occasion,
                notes = notes
            )
        )

        val outfitItems = getOutfitItemsForOutfit(outfitId)
        val distinctClothingIds = outfitItems.map { it.clothingItemId }.distinct()
        for (clothingId in distinctClothingIds) {
            val item = getClothingItemById(clothingId)
            if (item != null) {
                val updatedItem = item.copy(
                    wearCount = item.wearCount + 1,
                    lastWornDate = if (item.lastWornDate == null || dateIso >= item.lastWornDate) dateIso else item.lastWornDate
                )
                updateClothingItem(updatedItem)
            }
        }
        return true
    }

    @Transaction
    suspend fun recordClothingItemWornTransaction(clothingItemId: Long, dateIso: String, notes: String): Boolean {
        val existing = findSingleItemWearRecordOnDate(dateIso, clothingItemId)
        if (existing != null) return false

        val item = getClothingItemById(clothingItemId) ?: return false
        val updatedItem = item.copy(
            wearCount = item.wearCount + 1,
            lastWornDate = if (item.lastWornDate == null || dateIso >= item.lastWornDate) dateIso else item.lastWornDate
        )
        updateClothingItem(updatedItem)

        insertWearHistory(
            WearHistory(
                dateIso = dateIso,
                outfitId = null,
                clothingItemId = clothingItemId,
                title = item.name,
                occasion = item.occasion,
                notes = notes
            )
        )
        return true
    }

    // ==================== WISHLIST ITEMS ====================
    @Query("SELECT * FROM wishlist_items ORDER BY isPurchased ASC, dateAdded DESC")
    fun observeAllWishlistItems(): Flow<List<WishlistItem>>

    @Query("SELECT * FROM wishlist_items ORDER BY dateAdded DESC")
    suspend fun getAllWishlistItemsOnce(): List<WishlistItem>

    @Query("SELECT * FROM wishlist_items WHERE id = :id LIMIT 1")
    suspend fun getWishlistItemById(id: Long): WishlistItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: WishlistItem): Long

    @Update
    suspend fun updateWishlistItem(item: WishlistItem)

    @Query("DELETE FROM wishlist_items WHERE id = :id")
    suspend fun deleteWishlistItemById(id: Long)

    @Transaction
    suspend fun moveWishlistItemToWardrobeTransaction(wishlistId: Long, finalPrice: Double, purchaseDateIso: String): Long? {
        val wishlistItem = getWishlistItemById(wishlistId) ?: return null
        val updatedWishlist = wishlistItem.copy(
            isPurchased = true,
            purchasedPrice = if (finalPrice > 0.0) finalPrice else wishlistItem.estimatedPrice,
            purchasedDate = purchaseDateIso
        )
        updateWishlistItem(updatedWishlist)

        val clothingItem = ClothingItem(
            name = wishlistItem.name,
            mainPhotoPath = wishlistItem.imagePath,
            thumbnailPath = wishlistItem.imagePath,
            category = wishlistItem.category,
            subcategory = wishlistItem.subcategory,
            brand = wishlistItem.brand,
            color = wishlistItem.color,
            purchasePrice = updatedWishlist.purchasedPrice,
            purchaseDate = purchaseDateIso,
            purchaseLocation = wishlistItem.storeName,
            condition = "New with Tags",
            notes = wishlistItem.notes
        )
        return insertClothingItem(clothingItem)
    }

    // ==================== COLLECTIONS ====================
    @Query("SELECT * FROM collections ORDER BY dateCreated ASC")
    fun observeAllCollections(): Flow<List<Collection>>

    @Query("SELECT * FROM collections ORDER BY dateCreated ASC")
    suspend fun getAllCollectionsOnce(): List<Collection>

    @Query("SELECT * FROM collection_items ORDER BY dateAdded DESC")
    fun observeAllCollectionItems(): Flow<List<CollectionItem>>

    @Query("SELECT * FROM collection_items ORDER BY dateAdded DESC")
    suspend fun getAllCollectionItemsOnce(): List<CollectionItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: Collection): Long

    @Update
    suspend fun updateCollection(collection: Collection)

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollectionById(collectionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionItem(item: CollectionItem): Long

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId AND clothingItemId = :clothingItemId")
    suspend fun removeClothingFromCollection(collectionId: Long, clothingItemId: Long)

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId AND outfitId = :outfitId")
    suspend fun removeOutfitFromCollection(collectionId: Long, outfitId: Long)

    // ==================== TRIPS & PACKING ITEMS ====================
    @Query("SELECT * FROM trips ORDER BY departureDate ASC")
    fun observeAllTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips ORDER BY departureDate ASC")
    suspend fun getAllTripsOnce(): List<Trip>

    @Query("SELECT * FROM trips WHERE id = :tripId LIMIT 1")
    suspend fun getTripById(tripId: Long): Trip?

    @Query("SELECT * FROM packing_items ORDER BY isPacked ASC, id ASC")
    fun observeAllPackingItems(): Flow<List<PackingItem>>

    @Query("SELECT * FROM packing_items ORDER BY id ASC")
    suspend fun getAllPackingItemsOnce(): List<PackingItem>

    @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY id ASC")
    suspend fun getPackingItemsForTrip(tripId: Long): List<PackingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip): Long

    @Update
    suspend fun updateTrip(trip: Trip)

    @Query("DELETE FROM trips WHERE id = :tripId")
    suspend fun deleteTripById(tripId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackingItem(item: PackingItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackingItems(items: List<PackingItem>)

    @Update
    suspend fun updatePackingItem(item: PackingItem)

    @Query("DELETE FROM packing_items WHERE id = :id")
    suspend fun deletePackingItemById(id: Long)

    // ==================== USER PROFILE ====================
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfile)

    // ==================== REMINDERS ====================
    @Query("SELECT * FROM reminders ORDER BY targetDateIso ASC, targetTime ASC")
    fun observeAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders ORDER BY targetDateIso ASC, targetTime ASC")
    suspend fun getAllRemindersOnce(): List<Reminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder): Long

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    // ==================== APP PREFERENCES ====================
    @Query("SELECT * FROM app_preferences WHERE id = 1 LIMIT 1")
    fun observeAppPreferences(): Flow<AppPreferences?>

    @Query("SELECT * FROM app_preferences WHERE id = 1 LIMIT 1")
    suspend fun getAppPreferencesOnce(): AppPreferences?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppPreferences(preferences: AppPreferences)

    // ==================== FULL RESET & RESTORE ====================
    @Query("DELETE FROM clothing_items")
    suspend fun clearAllClothingItems()

    @Query("DELETE FROM outfits")
    suspend fun clearAllOutfits()

    @Query("DELETE FROM outfit_items")
    suspend fun clearAllOutfitItems()

    @Query("DELETE FROM outfit_schedules")
    suspend fun clearAllSchedules()

    @Query("DELETE FROM wear_history")
    suspend fun clearAllWearHistory()

    @Query("DELETE FROM wishlist_items")
    suspend fun clearAllWishlistItems()

    @Query("DELETE FROM collections")
    suspend fun clearAllCollections()

    @Query("DELETE FROM collection_items")
    suspend fun clearAllCollectionItems()

    @Query("DELETE FROM trips")
    suspend fun clearAllTrips()

    @Query("DELETE FROM packing_items")
    suspend fun clearAllPackingItems()

    @Query("DELETE FROM reminders")
    suspend fun clearAllReminders()

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    @Transaction
    suspend fun deleteAllUserDataTransaction() {
        clearAllPackingItems()
        clearAllTrips()
        clearAllCollectionItems()
        clearAllCollections()
        clearAllWishlistItems()
        clearAllWearHistory()
        clearAllSchedules()
        clearAllOutfitItems()
        clearAllOutfits()
        clearAllClothingItems()
        clearAllReminders()
        clearUserProfile()
        upsertUserProfile(UserProfile())
    }

    @Transaction
    suspend fun restoreFromBackupPayloadTransaction(payload: WearlyBackupPayload) {
        deleteAllUserDataTransaction()
        if (payload.clothingItems.isNotEmpty()) {
            insertClothingItems(payload.clothingItems)
        }
        for (outfit in payload.outfits) {
            insertOutfit(outfit)
        }
        if (payload.outfitItems.isNotEmpty()) {
            insertOutfitItems(payload.outfitItems)
        }
        for (schedule in payload.outfitSchedules) {
            insertSchedule(schedule)
        }
        for (history in payload.wearHistory) {
            insertWearHistory(history)
        }
        for (wish in payload.wishlistItems) {
            insertWishlistItem(wish)
        }
        for (col in payload.collections) {
            insertCollection(col)
        }
        for (colItem in payload.collectionItems) {
            insertCollectionItem(colItem)
        }
        for (trip in payload.trips) {
            insertTrip(trip)
        }
        if (payload.packingItems.isNotEmpty()) {
            insertPackingItems(payload.packingItems)
        }
        for (reminder in payload.reminders) {
            insertReminder(reminder)
        }
        payload.userProfile?.let { upsertUserProfile(it) }
        payload.appPreferences?.let { upsertAppPreferences(it) }
    }
}
