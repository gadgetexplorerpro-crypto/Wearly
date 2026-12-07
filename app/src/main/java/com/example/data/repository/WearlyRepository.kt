package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.data.local.Collection
import com.example.data.model.WardrobeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class WearlyRepository(
    private val context: Context,
    private val dao: WearlyDao
) {
    private val prefs by lazy {
        context.getSharedPreferences("wearly_preferences_store", Context.MODE_PRIVATE)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
        private const val KEY_PRO_ACTIVE = "is_wearly_pro_active"
    }

    val clothingItemsFlow: Flow<List<ClothingItem>> = dao.observeAllClothingItems()
    val outfitsFlow: Flow<List<Outfit>> = dao.observeAllOutfits()
    val outfitItemsFlow: Flow<List<OutfitItem>> = dao.observeAllOutfitItems()
    val schedulesFlow: Flow<List<OutfitSchedule>> = dao.observeAllSchedules()
    val wearHistoryFlow: Flow<List<WearHistory>> = dao.observeAllWearHistory()
    val wishlistFlow: Flow<List<WishlistItem>> = dao.observeAllWishlistItems()
    val collectionsFlow: Flow<List<Collection>> = dao.observeAllCollections()
    val collectionItemsFlow: Flow<List<CollectionItem>> = dao.observeAllCollectionItems()
    val tripsFlow: Flow<List<Trip>> = dao.observeAllTrips()
    val packingItemsFlow: Flow<List<PackingItem>> = dao.observeAllPackingItems()
    val userProfileFlow: Flow<UserProfile> = dao.observeUserProfile().map { it ?: UserProfile() }
    val remindersFlow: Flow<List<Reminder>> = dao.observeAllReminders()
    val appPreferencesFlow: Flow<AppPreferences> = dao.observeAppPreferences().map { it ?: AppPreferences() }

    val outfitsDetailedFlow: Flow<List<OutfitDetailed>> = combine(
        outfitsFlow,
        outfitItemsFlow,
        clothingItemsFlow
    ) { outfits, outfitItems, clothingList ->
        val clothingById = clothingList.associateBy { it.id }
        outfits.map { outfit ->
            val pairs = outfitItems
                .filter { it.outfitId == outfit.id }
                .sortedBy { it.displayOrder }
                .mapNotNull { link ->
                    clothingById[link.clothingItemId]?.let { item -> link to item }
                }
            OutfitDetailed(outfit = outfit, items = pairs)
        }
    }

    val collectionsDetailedFlow: Flow<List<CollectionDetailed>> = combine(
        collectionsFlow,
        collectionItemsFlow,
        clothingItemsFlow,
        outfitsFlow
    ) { collections, links, clothingList, outfits ->
        val clothingById = clothingList.associateBy { it.id }
        val outfitById = outfits.associateBy { it.id }
        collections.map { col ->
            val colLinks = links.filter { it.collectionId == col.id }
            val colClothing = colLinks.mapNotNull { it.clothingItemId?.let { id -> clothingById[id] } }.distinctBy { it.id }
            val colOutfits = colLinks.mapNotNull { it.outfitId?.let { id -> outfitById[id] } }.distinctBy { it.id }
            CollectionDetailed(
                collection = col,
                clothingItems = colClothing,
                outfits = colOutfits
            )
        }
    }

    val tripsDetailedFlow: Flow<List<TripDetailed>> = combine(
        tripsFlow,
        packingItemsFlow
    ) { trips, packingItems ->
        trips.map { trip ->
            TripDetailed(
                trip = trip,
                packingItems = packingItems.filter { it.tripId == trip.id }
            )
        }
    }

    // ==================== CLOTHING CRUD ====================
    suspend fun saveClothingItem(item: ClothingItem): Long = withContext(Dispatchers.IO) {
        if (item.id == 0L) {
            dao.insertClothingItem(item)
        } else {
            dao.updateClothingItem(item)
            item.id
        }
    }

    suspend fun duplicateClothingItem(item: ClothingItem): Long = withContext(Dispatchers.IO) {
        val copy = item.copy(
            id = 0L,
            name = "${item.name} (Copy)",
            dateAdded = System.currentTimeMillis(),
            wearCount = 0,
            lastWornDate = null
        )
        dao.insertClothingItem(copy)
    }

    suspend fun toggleClothingFavorite(item: ClothingItem) = withContext(Dispatchers.IO) {
        dao.updateClothingItem(item.copy(isFavorite = !item.isFavorite))
    }

    suspend fun toggleClothingArchive(item: ClothingItem) = withContext(Dispatchers.IO) {
        dao.updateClothingItem(item.copy(isArchived = !item.isArchived))
    }

    suspend fun deleteClothingItem(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteClothingItemById(id)
    }

    suspend fun recordSingleItemWorn(clothingItemId: Long, dateIso: String, notes: String): Boolean =
        withContext(Dispatchers.IO) {
            dao.recordClothingItemWornTransaction(clothingItemId, dateIso, notes)
        }

    // ==================== OUTFIT CRUD ====================
    suspend fun saveOutfitWithItems(
        outfit: Outfit,
        items: List<Pair<Long, String>>
    ): Long = withContext(Dispatchers.IO) {
        dao.saveOutfitWithItems(outfit, items)
    }

    suspend fun duplicateOutfit(detailed: OutfitDetailed): Long = withContext(Dispatchers.IO) {
        val copyOutfit = detailed.outfit.copy(
            id = 0L,
            title = "${detailed.outfit.title} (Copy)",
            dateCreated = System.currentTimeMillis(),
            wearCount = 0,
            lastWornDate = null
        )
        val links = detailed.items.map { (link, item) -> item.id to link.slotRole }
        dao.saveOutfitWithItems(copyOutfit, links)
    }

    suspend fun toggleOutfitFavorite(outfit: Outfit) = withContext(Dispatchers.IO) {
        dao.updateOutfit(outfit.copy(isFavorite = !outfit.isFavorite))
    }

    suspend fun deleteOutfit(outfitId: Long) = withContext(Dispatchers.IO) {
        dao.deleteOutfitById(outfitId)
    }

    suspend fun recordOutfitWorn(outfitId: Long, dateIso: String, notes: String): Boolean =
        withContext(Dispatchers.IO) {
            dao.recordOutfitWornTransaction(outfitId, dateIso, notes)
        }

    // ==================== CALENDAR SCHEDULES ====================
    suspend fun saveSchedule(schedule: OutfitSchedule): Long = withContext(Dispatchers.IO) {
        if (schedule.id == 0L) {
            dao.insertSchedule(schedule)
        } else {
            dao.updateSchedule(schedule)
            schedule.id
        }
    }

    suspend fun deleteSchedule(scheduleId: Long) = withContext(Dispatchers.IO) {
        dao.deleteScheduleById(scheduleId)
    }

    // ==================== WISHLIST ====================
    suspend fun saveWishlistItem(item: WishlistItem): Long = withContext(Dispatchers.IO) {
        if (item.id == 0L) {
            dao.insertWishlistItem(item)
        } else {
            dao.updateWishlistItem(item)
            item.id
        }
    }

    suspend fun deleteWishlistItem(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteWishlistItemById(id)
    }

    suspend fun movePurchasedWishlistToWardrobe(
        wishlistId: Long,
        finalPrice: Double,
        purchaseDateIso: String
    ): Long? = withContext(Dispatchers.IO) {
        dao.moveWishlistItemToWardrobeTransaction(wishlistId, finalPrice, purchaseDateIso)
    }

    // ==================== COLLECTIONS ====================
    suspend fun saveCollection(collection: Collection): Long = withContext(Dispatchers.IO) {
        if (collection.id == 0L) {
            dao.insertCollection(collection)
        } else {
            dao.updateCollection(collection)
            collection.id
        }
    }

    suspend fun deleteCollection(collectionId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCollectionById(collectionId)
    }

    suspend fun addClothingToCollection(collectionId: Long, clothingItemId: Long) =
        withContext(Dispatchers.IO) {
            dao.removeClothingFromCollection(collectionId, clothingItemId)
            dao.insertCollectionItem(
                CollectionItem(
                    collectionId = collectionId,
                    clothingItemId = clothingItemId
                )
            )
        }

    suspend fun removeClothingFromCollection(collectionId: Long, clothingItemId: Long) =
        withContext(Dispatchers.IO) {
            dao.removeClothingFromCollection(collectionId, clothingItemId)
        }

    suspend fun addOutfitToCollection(collectionId: Long, outfitId: Long) =
        withContext(Dispatchers.IO) {
            dao.removeOutfitFromCollection(collectionId, outfitId)
            dao.insertCollectionItem(
                CollectionItem(
                    collectionId = collectionId,
                    outfitId = outfitId
                )
            )
        }

    suspend fun removeOutfitFromCollection(collectionId: Long, outfitId: Long) =
        withContext(Dispatchers.IO) {
            dao.removeOutfitFromCollection(collectionId, outfitId)
        }

    // ==================== TRIPS & PACKING ====================
    suspend fun saveTrip(trip: Trip): Long = withContext(Dispatchers.IO) {
        if (trip.id == 0L) {
            dao.insertTrip(trip)
        } else {
            dao.updateTrip(trip)
            trip.id
        }
    }

    suspend fun deleteTrip(tripId: Long) = withContext(Dispatchers.IO) {
        dao.deleteTripById(tripId)
    }

    suspend fun addPackingItem(item: PackingItem): Long = withContext(Dispatchers.IO) {
        dao.insertPackingItem(item)
    }

    suspend fun togglePackingItemPacked(item: PackingItem) = withContext(Dispatchers.IO) {
        dao.updatePackingItem(item.copy(isPacked = !item.isPacked))
    }

    suspend fun deletePackingItem(id: Long) = withContext(Dispatchers.IO) {
        dao.deletePackingItemById(id)
    }

    suspend fun duplicateTripFromTemplate(source: TripDetailed, newTitle: String, depDate: String, retDate: String): Long =
        withContext(Dispatchers.IO) {
            val newTripId = dao.insertTrip(
                source.trip.copy(
                    id = 0L,
                    title = newTitle,
                    departureDate = depDate,
                    returnDate = retDate,
                    isTemplate = false,
                    dateCreated = System.currentTimeMillis()
                )
            )
            val clonedItems = source.packingItems.map {
                it.copy(
                    id = 0L,
                    tripId = newTripId,
                    isPacked = false
                )
            }
            if (clonedItems.isNotEmpty()) {
                dao.insertPackingItems(clonedItems)
            }
            newTripId
        }

    // ==================== PROFILE, REMINDERS & PREFERENCES ====================
    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        dao.upsertUserProfile(profile.copy(id = 1))
    }

    suspend fun saveReminder(reminder: Reminder): Long = withContext(Dispatchers.IO) {
        if (reminder.id == 0L) {
            dao.insertReminder(reminder)
        } else {
            dao.updateReminder(reminder)
            reminder.id
        }
    }

    suspend fun toggleReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        dao.updateReminder(reminder.copy(isEnabled = !reminder.isEnabled))
    }

    suspend fun deleteReminder(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteReminderById(id)
    }

    suspend fun saveAppPreferences(preferences: AppPreferences) = withContext(Dispatchers.IO) {
        dao.upsertAppPreferences(preferences.copy(id = 1))
        prefs.edit()
            .putString(KEY_THEME_MODE, preferences.themeMode)
            .putString(KEY_CURRENCY_SYMBOL, preferences.currencySymbol)
            .putBoolean(KEY_PRO_ACTIVE, preferences.isWearlyProSubscribed)
            .apply()
    }

    // ==================== BACKUP, EXPORT & RESET ====================
    suspend fun createBackupJsonString(): String = withContext(Dispatchers.IO) {
        val payload = WearlyBackupPayload(
            clothingItems = dao.getAllClothingItemsOnce(),
            outfits = dao.getAllOutfitsOnce(),
            outfitItems = dao.getAllOutfitItemsOnce(),
            outfitSchedules = dao.getAllSchedulesOnce(),
            wearHistory = dao.getAllWearHistoryOnce(),
            wishlistItems = dao.getAllWishlistItemsOnce(),
            collections = dao.getAllCollectionsOnce(),
            collectionItems = dao.getAllCollectionItemsOnce(),
            trips = dao.getAllTripsOnce(),
            packingItems = dao.getAllPackingItemsOnce(),
            userProfile = dao.getUserProfileOnce(),
            reminders = dao.getAllRemindersOnce(),
            appPreferences = dao.getAppPreferencesOnce()
        )
        WearlyBackupJsonCodec.encode(payload)
    }

    suspend fun restoreFromBackupJsonString(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = WearlyBackupJsonCodec.decode(json)
            dao.restoreFromBackupPayloadTransaction(payload)
            if (dao.getAllCollectionsOnce().isEmpty()) {
                WardrobeCatalog.defaultCollections.forEach { (name, desc, season) ->
                    dao.insertCollection(Collection(name = name, description = desc, seasonTag = season))
                }
            }
            payload.clothingItems.size + payload.outfits.size
        }
    }

    suspend fun deleteAllPersonalData() = withContext(Dispatchers.IO) {
        dao.deleteAllUserDataTransaction()
        com.example.util.ImageStorageManager.clearAllStoredPhotos(context)
        WardrobeCatalog.defaultCollections.forEach { (name, desc, season) ->
            dao.insertCollection(Collection(name = name, description = desc, seasonTag = season))
        }
    }
}
