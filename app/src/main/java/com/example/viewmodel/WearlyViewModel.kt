package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.billing.BillingUiState
import com.example.billing.WearlyBillingManager
import com.example.billing.WearlyPlanOffer
import com.example.data.local.*
import com.example.data.local.Collection
import com.example.data.repository.WearlyRepository
import com.example.domain.RuleBasedOutfitEngine
import com.example.domain.RuleBasedOutfitSuggestion
import com.example.util.ImageStorageManager
import com.example.util.StoredPhotoResult
import com.example.util.WearlyNotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class WardrobeStatistics(
    val totalClothingItems: Int = 0,
    val totalOutfits: Int = 0,
    val clothingByCategory: List<Pair<String, Int>> = emptyList(),
    val clothingByColor: List<Pair<String, Int>> = emptyList(),
    val clothingBySeason: List<Pair<String, Int>> = emptyList(),
    val mostWornClothing: List<ClothingItem> = emptyList(),
    val leastWornClothing: List<ClothingItem> = emptyList(),
    val neverWornItems: List<ClothingItem> = emptyList(),
    val totalPurchaseValue: Double = 0.0,
    val averageCostPerWear: Double = 0.0,
    val monthlyOutfitActivity: List<Pair<String, Int>> = emptyList(),
    val wardrobeUsagePercentage: Int = 0,
    val favoriteCategories: List<Pair<String, Int>> = emptyList()
)

class WearlyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = WearlyDatabase.getInstance(application)
    val repository = WearlyRepository(application, database.wearlyDao())

    val billingManager = WearlyBillingManager(
        context = application,
        scope = viewModelScope,
        onEntitlementVerified = { isPro, planId ->
            viewModelScope.launch {
                val currentPrefs = appPreferences.value
                if (currentPrefs.isWearlyProSubscribed != isPro || currentPrefs.activePlanId != planId) {
                    repository.saveAppPreferences(
                        currentPrefs.copy(
                            isWearlyProSubscribed = isPro,
                            activePlanId = planId
                        )
                    )
                }
            }
        }
    )

    val billingState: StateFlow<BillingUiState> = billingManager.billingState

    val clothingItems: StateFlow<List<ClothingItem>> = repository.clothingItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val outfitsDetailed: StateFlow<List<OutfitDetailed>> = repository.outfitsDetailedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<OutfitSchedule>> = repository.schedulesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wearHistory: StateFlow<List<WearHistory>> = repository.wearHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.wishlistFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collectionsDetailed: StateFlow<List<CollectionDetailed>> = repository.collectionsDetailedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tripsDetailed: StateFlow<List<TripDetailed>> = repository.tripsDetailedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val reminders: StateFlow<List<Reminder>> = repository.remindersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appPreferences: StateFlow<AppPreferences> = repository.appPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _suggestionSeed = MutableStateFlow(System.currentTimeMillis())
    private val _suggestionOccasionFilter = MutableStateFlow<String?>(null)
    val suggestionOccasionFilter: StateFlow<String?> = _suggestionOccasionFilter.asStateFlow()

    private val _suggestionSeasonFilter = MutableStateFlow<String?>(null)
    val suggestionSeasonFilter: StateFlow<String?> = _suggestionSeasonFilter.asStateFlow()

    private val _suggestionFavoritesOnly = MutableStateFlow(false)
    val suggestionFavoritesOnly: StateFlow<Boolean> = _suggestionFavoritesOnly.asStateFlow()

    val ruleBasedSuggestions: StateFlow<List<RuleBasedOutfitSuggestion>> = combine(
        clothingItems,
        outfitsDetailed,
        wearHistory,
        combine(
            _suggestionOccasionFilter,
            _suggestionSeasonFilter,
            _suggestionFavoritesOnly,
            _suggestionSeed
        ) { occ, sea, fav, seed -> SuggestionParams(occ, sea, fav, seed) }
    ) { items, outfits, history, params ->
        RuleBasedOutfitEngine.generateSuggestions(
            allItems = items,
            savedOutfits = outfits,
            recentHistory = history,
            targetOccasion = params.occasion,
            targetSeason = params.season,
            favoritesOnly = params.favoritesOnly,
            randomizeSeed = params.seed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private data class SuggestionParams(
        val occasion: String?,
        val season: String?,
        val favoritesOnly: Boolean,
        val seed: Long
    )

    val statistics: StateFlow<WardrobeStatistics> = combine(
        clothingItems,
        outfitsDetailed,
        wearHistory
    ) { items, outfits, history ->
        val activeItems = items.filter { !it.isArchived }
        val byCategory = activeItems.groupingBy { it.category }.eachCount()
            .entries.sortedByDescending { it.value }.map { it.key to it.value }
        val byColor = activeItems.groupingBy { it.color }.eachCount()
            .entries.sortedByDescending { it.value }.map { it.key to it.value }
        val bySeason = activeItems.groupingBy { it.season }.eachCount()
            .entries.sortedByDescending { it.value }.map { it.key to it.value }

        val wornItems = activeItems.filter { it.wearCount > 0 }
        val mostWorn = wornItems.sortedByDescending { it.wearCount }.take(5)
        val leastWorn = activeItems.sortedWith(compareBy<ClothingItem> { it.wearCount }.thenBy { it.dateAdded }).take(5)
        val neverWorn = activeItems.filter { it.wearCount == 0 }

        val totalPurchaseValue = activeItems.sumOf { it.purchasePrice }
        // Cost per wear = Purchase price divided by number of times worn (handling zero wear counts safely)
        val pricedItems = activeItems.filter { it.purchasePrice > 0.0 }
        val avgCpw = if (pricedItems.isNotEmpty()) {
            pricedItems.map { item ->
                if (item.wearCount > 0) item.purchasePrice / item.wearCount.toDouble() else item.purchasePrice
            }.average()
        } else {
            0.0
        }

        val monthlyActivity = history
            .groupingBy { it.dateIso.take(7) } // YYYY-MM
            .eachCount()
            .entries
            .sortedBy { it.key }
            .takeLast(6)
            .map { it.key to it.value }

        val usagePct = if (activeItems.isNotEmpty()) {
            ((wornItems.size.toDouble() / activeItems.size.toDouble()) * 100.0).toInt()
        } else {
            0
        }

        val favCategories = activeItems.filter { it.isFavorite }
            .groupingBy { it.category }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        WardrobeStatistics(
            totalClothingItems = activeItems.size,
            totalOutfits = outfits.size,
            clothingByCategory = byCategory,
            clothingByColor = byColor,
            clothingBySeason = bySeason,
            mostWornClothing = mostWorn,
            leastWornClothing = leastWorn,
            neverWornItems = neverWorn,
            totalPurchaseValue = totalPurchaseValue,
            averageCostPerWear = avgCpw,
            monthlyOutfitActivity = monthlyActivity,
            wardrobeUsagePercentage = usagePct,
            favoriteCategories = favCategories
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WardrobeStatistics())

    init {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(350L)
            billingManager.startConnection()
        }
    }

    fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    // ==================== SUGGESTION CONTROLS ====================
    fun setSuggestionFilters(occasion: String?, season: String?, favoritesOnly: Boolean) {
        _suggestionOccasionFilter.value = occasion
        _suggestionSeasonFilter.value = season
        _suggestionFavoritesOnly.value = favoritesOnly
        _suggestionSeed.value = System.currentTimeMillis()
    }

    fun regenerateSuggestions() {
        _suggestionSeed.value = System.currentTimeMillis() + Random().nextLong()
    }

    // ==================== CLOTHING ACTIONS ====================
    fun canAddMoreClothing(): Boolean {
        val isPro = appPreferences.value.isWearlyProSubscribed
        if (isPro) return true
        return clothingItems.value.size < WearlyBillingManager.FREE_MAX_CLOTHING_ITEMS
    }

    fun saveClothingItem(item: ClothingItem, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            if (item.id == 0L && !canAddMoreClothing()) {
                _toastMessage.value = "Free version supports up to ${WearlyBillingManager.FREE_MAX_CLOTHING_ITEMS} wardrobe pieces. Upgrade to Wearly Pro for unlimited storage."
                return@launch
            }
            val savedId = repository.saveClothingItem(item)
            _toastMessage.value = if (item.id == 0L) "Added '${item.name}' to your wardrobe." else "Updated '${item.name}'."
            onSaved(savedId)
        }
    }

    fun duplicateClothingItem(item: ClothingItem) {
        viewModelScope.launch {
            if (!canAddMoreClothing()) {
                _toastMessage.value = "Free limit reached (${WearlyBillingManager.FREE_MAX_CLOTHING_ITEMS} items). Upgrade to Wearly Pro."
                return@launch
            }
            repository.duplicateClothingItem(item)
            _toastMessage.value = "Duplicated '${item.name}'."
        }
    }

    fun toggleClothingFavorite(item: ClothingItem) {
        viewModelScope.launch {
            repository.toggleClothingFavorite(item)
        }
    }

    fun toggleClothingArchive(item: ClothingItem) {
        viewModelScope.launch {
            repository.toggleClothingArchive(item)
            _toastMessage.value = if (!item.isArchived) "Archived '${item.name}'." else "Restored '${item.name}' to active closet."
        }
    }

    fun deleteClothingItem(item: ClothingItem) {
        viewModelScope.launch {
            repository.deleteClothingItem(item.id)
            _toastMessage.value = "Removed '${item.name}' from wardrobe."
        }
    }

    fun markClothingItemWorn(item: ClothingItem, dateIso: String = todayIsoDate(), notes: String = "") {
        viewModelScope.launch {
            val recorded = repository.recordSingleItemWorn(item.id, dateIso, notes)
            if (recorded) {
                _toastMessage.value = "Recorded wearing '${item.name}' on $dateIso."
            } else {
                _toastMessage.value = "'${item.name}' is already recorded as worn on $dateIso."
            }
        }
    }

    suspend fun importUriPhoto(uri: Uri): StoredPhotoResult? {
        return ImageStorageManager.importAndCreateThumbnail(getApplication(), uri)
    }

    suspend fun importCapturedPhotoFile(file: File): StoredPhotoResult? {
        return ImageStorageManager.importFromCapturedFile(getApplication(), file)
    }

    // ==================== OUTFIT ACTIONS ====================
    fun canAddMoreOutfits(): Boolean {
        val isPro = appPreferences.value.isWearlyProSubscribed
        if (isPro) return true
        return outfitsDetailed.value.size < WearlyBillingManager.FREE_MAX_OUTFITS
    }

    fun saveOutfit(
        outfit: Outfit,
        selectedItemsWithRoles: List<Pair<Long, String>>,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            if (outfit.id == 0L && !canAddMoreOutfits()) {
                _toastMessage.value = "Free tier supports up to ${WearlyBillingManager.FREE_MAX_OUTFITS} outfits. Upgrade to Wearly Pro for unlimited outfits."
                return@launch
            }
            val savedId = repository.saveOutfitWithItems(outfit, selectedItemsWithRoles)
            _toastMessage.value = "Saved outfit '${outfit.title}'."
            onSaved(savedId)
        }
    }

    fun saveRuleSuggestionAsOutfit(suggestion: RuleBasedOutfitSuggestion) {
        viewModelScope.launch {
            if (!canAddMoreOutfits()) {
                _toastMessage.value = "Free tier outfit limit reached. Upgrade to Wearly Pro."
                return@launch
            }
            val coverPath = suggestion.itemsWithRoles.firstOrNull()?.first?.mainPhotoPath.orEmpty()
            val outfit = Outfit(
                title = suggestion.title,
                description = suggestion.ruleExplanation.joinToString(" • "),
                coverImagePath = coverPath,
                occasion = suggestion.occasion,
                season = suggestion.season,
                colorCombination = suggestion.colorHarmonySummary
            )
            val links = suggestion.itemsWithRoles.map { it.first.id to it.second }
            repository.saveOutfitWithItems(outfit, links)
            _toastMessage.value = "Saved '${suggestion.title}' to Outfits."
        }
    }

    fun duplicateOutfit(detailed: OutfitDetailed) {
        viewModelScope.launch {
            if (!canAddMoreOutfits()) {
                _toastMessage.value = "Free tier outfit limit reached. Upgrade to Wearly Pro."
                return@launch
            }
            repository.duplicateOutfit(detailed)
            _toastMessage.value = "Duplicated '${detailed.outfit.title}'."
        }
    }

    fun toggleOutfitFavorite(outfit: Outfit) {
        viewModelScope.launch {
            repository.toggleOutfitFavorite(outfit)
        }
    }

    fun deleteOutfit(outfit: Outfit) {
        viewModelScope.launch {
            repository.deleteOutfit(outfit.id)
            _toastMessage.value = "Deleted outfit '${outfit.title}'."
        }
    }

    fun markOutfitWorn(outfit: Outfit, dateIso: String = todayIsoDate(), notes: String = "") {
        viewModelScope.launch {
            val recorded = repository.recordOutfitWorn(outfit.id, dateIso, notes)
            if (recorded) {
                _toastMessage.value = "Marked '${outfit.title}' as worn on $dateIso. Wardrobe counts updated."
            } else {
                _toastMessage.value = "'${outfit.title}' was already logged as worn on $dateIso."
            }
        }
    }

    fun shareOutfitAsImage(outfitDetailed: OutfitDetailed) {
        viewModelScope.launch {
            val file = ImageStorageManager.renderOutfitLookbookImage(getApplication(), outfitDetailed)
            ImageStorageManager.shareFileViaIntent(
                context = getApplication(),
                file = file,
                mimeType = "image/png",
                chooserTitle = "Share ${outfitDetailed.outfit.title} Lookbook"
            )
        }
    }

    fun saveOutfitImageToDevice(outfitDetailed: OutfitDetailed) {
        viewModelScope.launch {
            val result = ImageStorageManager.saveOutfitImageToGallery(getApplication(), outfitDetailed)
            result.fold(
                onSuccess = { fileName ->
                    _toastMessage.value = "Saved outfit lookbook '$fileName' to Pictures/Wearly."
                },
                onFailure = { err ->
                    _toastMessage.value = "Could not save image: ${err.message ?: "Storage error"}"
                }
            )
        }
    }

    // ==================== CALENDAR SCHEDULING ====================
    fun scheduleOutfitForDate(
        dateIso: String,
        outfitId: Long,
        occasionLabel: String,
        notes: String,
        recurrenceRule: String,
        reminderEnabled: Boolean,
        reminderTime: String,
        existingScheduleId: Long = 0L
    ) {
        viewModelScope.launch {
            val schedule = OutfitSchedule(
                id = existingScheduleId,
                dateIso = dateIso,
                outfitId = outfitId,
                occasionLabel = occasionLabel,
                notes = notes,
                recurrenceRule = recurrenceRule,
                reminderEnabled = reminderEnabled,
                reminderTime = reminderTime
            )
            val savedId = repository.saveSchedule(schedule)
            val outfitName = outfitsDetailed.value.firstOrNull { it.outfit.id == outfitId }?.outfit?.title ?: "Planned Look"
            if (reminderEnabled) {
                WearlyNotificationHelper.scheduleReminderWork(
                    context = getApplication(),
                    uniqueTag = "schedule_$savedId",
                    title = "Planned Outfit for $dateIso",
                    message = "$outfitName (${occasionLabel.ifEmpty { "Everyday" }})",
                    type = "TOMORROW_OUTFIT",
                    targetDateIso = dateIso,
                    targetTime = reminderTime
                )
            } else {
                WearlyNotificationHelper.cancelReminderWork(getApplication(), "schedule_$savedId")
            }
            _toastMessage.value = "Scheduled '$outfitName' for $dateIso."
        }
    }

    fun deleteSchedule(schedule: OutfitSchedule) {
        viewModelScope.launch {
            repository.deleteSchedule(schedule.id)
            WearlyNotificationHelper.cancelReminderWork(getApplication(), "schedule_${schedule.id}")
            _toastMessage.value = "Removed scheduled outfit for ${schedule.dateIso}."
        }
    }

    // ==================== WISHLIST ====================
    fun saveWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.saveWishlistItem(item)
            _toastMessage.value = if (item.id == 0L) "Added '${item.name}' to Wishlist." else "Updated '${item.name}'."
        }
    }

    fun deleteWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.deleteWishlistItem(item.id)
            _toastMessage.value = "Removed '${item.name}' from Wishlist."
        }
    }

    fun markWishlistPurchasedAndMoveToWardrobe(item: WishlistItem, finalPrice: Double) {
        viewModelScope.launch {
            val newClothingId = repository.movePurchasedWishlistToWardrobe(
                wishlistId = item.id,
                finalPrice = finalPrice,
                purchaseDateIso = todayIsoDate()
            )
            if (newClothingId != null) {
                _toastMessage.value = "Purchased '${item.name}' and added it directly to your Digital Wardrobe!"
            }
        }
    }

    // ==================== COLLECTIONS ====================
    fun canAddMoreCollections(): Boolean {
        val isPro = appPreferences.value.isWearlyProSubscribed
        if (isPro) return true
        return collectionsDetailed.value.size < WearlyBillingManager.FREE_MAX_COLLECTIONS
    }

    fun saveCollection(collection: Collection) {
        viewModelScope.launch {
            if (collection.id == 0L && !canAddMoreCollections()) {
                _toastMessage.value = "Free version supports up to ${WearlyBillingManager.FREE_MAX_COLLECTIONS} collections. Upgrade to Wearly Pro for unlimited capsules."
                return@launch
            }
            repository.saveCollection(collection)
            _toastMessage.value = "Saved collection '${collection.name}'."
        }
    }

    fun deleteCollection(collection: Collection) {
        viewModelScope.launch {
            repository.deleteCollection(collection.id)
            _toastMessage.value = "Deleted collection '${collection.name}'."
        }
    }

    fun toggleClothingInCollection(collectionId: Long, clothingItemId: Long, currentlyInCollection: Boolean) {
        viewModelScope.launch {
            if (currentlyInCollection) {
                repository.removeClothingFromCollection(collectionId, clothingItemId)
            } else {
                repository.addClothingToCollection(collectionId, clothingItemId)
            }
        }
    }

    fun toggleOutfitInCollection(collectionId: Long, outfitId: Long, currentlyInCollection: Boolean) {
        viewModelScope.launch {
            if (currentlyInCollection) {
                repository.removeOutfitFromCollection(collectionId, outfitId)
            } else {
                repository.addOutfitToCollection(collectionId, outfitId)
            }
        }
    }

    // ==================== TRAVEL PACKING ====================
    fun saveTrip(trip: Trip, initialOutfitIds: List<Long> = emptyList(), initialClothingIds: List<Long> = emptyList()) {
        viewModelScope.launch {
            val tripId = repository.saveTrip(trip)
            val allClothes = clothingItems.value.associateBy { it.id }
            val allOutfits = outfitsDetailed.value.associateBy { it.outfit.id }

            for (outfitId in initialOutfitIds) {
                val detailed = allOutfits[outfitId] ?: continue
                repository.addPackingItem(
                    PackingItem(
                        tripId = tripId,
                        outfitId = outfitId,
                        label = "Outfit: ${detailed.outfit.title}",
                        category = "Outfits"
                    )
                )
                detailed.items.forEach { (_, piece) ->
                    repository.addPackingItem(
                        PackingItem(
                            tripId = tripId,
                            clothingItemId = piece.id,
                            label = "${piece.name} (${piece.color})",
                            category = piece.category
                        )
                    )
                }
            }
            for (clothingId in initialClothingIds) {
                val piece = allClothes[clothingId] ?: continue
                repository.addPackingItem(
                    PackingItem(
                        tripId = tripId,
                        clothingItemId = piece.id,
                        label = "${piece.name} (${piece.color})",
                        category = piece.category
                    )
                )
            }
            _toastMessage.value = "Saved travel plan '${trip.title}' (${trip.destination})."
        }
    }

    fun duplicateTripFromTemplate(template: TripDetailed, newTitle: String, depDate: String, retDate: String) {
        viewModelScope.launch {
            repository.duplicateTripFromTemplate(template, newTitle, depDate, retDate)
            _toastMessage.value = "Created trip '$newTitle' from packing template."
        }
    }

    fun addPackingChecklistItem(tripId: Long, label: String, category: String, clothingItemId: Long? = null, outfitId: Long? = null) {
        viewModelScope.launch {
            repository.addPackingItem(
                PackingItem(
                    tripId = tripId,
                    clothingItemId = clothingItemId,
                    outfitId = outfitId,
                    label = label,
                    category = category
                )
            )
        }
    }

    fun togglePackingItem(item: PackingItem) {
        viewModelScope.launch {
            repository.togglePackingItemPacked(item)
        }
    }

    fun deletePackingItem(item: PackingItem) {
        viewModelScope.launch {
            repository.deletePackingItem(item.id)
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            repository.deleteTrip(trip.id)
            _toastMessage.value = "Deleted trip '${trip.title}'."
        }
    }

    // ==================== PROFILE, REMINDERS & SETTINGS ====================
    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
            _toastMessage.value = "Personal style & size profile updated."
        }
    }

    fun saveCustomReminder(title: String, message: String, type: String, dateIso: String, time: String) {
        viewModelScope.launch {
            val savedId = repository.saveReminder(
                Reminder(
                    title = title,
                    message = message,
                    reminderType = type,
                    targetDateIso = dateIso,
                    targetTime = time,
                    isEnabled = true
                )
            )
            WearlyNotificationHelper.scheduleReminderWork(
                context = getApplication(),
                uniqueTag = "custom_reminder_$savedId",
                title = title,
                message = message,
                type = type,
                targetDateIso = dateIso,
                targetTime = time
            )
            _toastMessage.value = "Scheduled reminder '$title' for $dateIso at $time."
        }
    }

    fun toggleReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.toggleReminder(reminder)
            if (reminder.isEnabled) {
                WearlyNotificationHelper.cancelReminderWork(getApplication(), "custom_reminder_${reminder.id}")
            } else {
                WearlyNotificationHelper.scheduleReminderWork(
                    context = getApplication(),
                    uniqueTag = "custom_reminder_${reminder.id}",
                    title = reminder.title,
                    message = reminder.message,
                    type = reminder.reminderType,
                    targetDateIso = reminder.targetDateIso,
                    targetTime = reminder.targetTime
                )
            }
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder.id)
            WearlyNotificationHelper.cancelReminderWork(getApplication(), "custom_reminder_${reminder.id}")
        }
    }

    fun updateAppPreferences(preferences: AppPreferences) {
        viewModelScope.launch {
            repository.saveAppPreferences(preferences)
        }
    }

    // ==================== EXPORT, PDF, BACKUP & RESTORE ====================
    fun exportPdfWardrobeReport() {
        viewModelScope.launch {
            val pdfFile = ImageStorageManager.generateWardrobePdfReport(
                context = getApplication(),
                clothingItems = clothingItems.value,
                outfits = outfitsDetailed.value,
                history = wearHistory.value,
                currencySymbol = appPreferences.value.currencySymbol
            )
            ImageStorageManager.shareFileViaIntent(
                context = getApplication(),
                file = pdfFile,
                mimeType = "application/pdf",
                chooserTitle = "Export Wearly PDF Wardrobe Report"
            )
        }
    }

    fun exportBackupJsonFile() {
        viewModelScope.launch {
            val json = repository.createBackupJsonString()
            val dir = File(getApplication<Application>().cacheDir, "exports")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "wearly_backup_${todayIsoDate()}.json")
            file.writeText(json)
            ImageStorageManager.shareFileViaIntent(
                context = getApplication(),
                file = file,
                mimeType = "application/json",
                chooserTitle = "Export Wearly Offline Backup (.json)"
            )
        }
    }

    fun restoreFromBackupUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: throw IllegalArgumentException("Could not read selected backup file.")
                val result = repository.restoreFromBackupJsonString(json)
                result.fold(
                    onSuccess = { count ->
                        _toastMessage.value = "Restored backup ($count wardrobe & outfit records)."
                    },
                    onFailure = { err ->
                        _toastMessage.value = "Restore failed: ${err.message}"
                    }
                )
            }.onFailure { err ->
                _toastMessage.value = "Restore failed: ${err.message}"
            }
        }
    }

    fun clearExportCache() {
        viewModelScope.launch {
            val bytes = ImageStorageManager.clearImageExportCache(getApplication())
            val kb = bytes / 1024
            _toastMessage.value = "Cleared temporary export cache (${kb} KB freed)."
        }
    }

    fun deleteAllPersonalData() {
        viewModelScope.launch {
            repository.deleteAllPersonalData()
            _toastMessage.value = "All personal wardrobe, outfit, and profile data deleted."
        }
    }

    // ==================== GOOGLE PLAY BILLING ====================
    fun launchSubscriptionPurchase(activity: Activity, plan: WearlyPlanOffer) {
        billingManager.launchPurchaseFlow(activity, plan)
    }

    fun restoreSubscriptionPurchases() {
        billingManager.restorePurchases()
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }
}
