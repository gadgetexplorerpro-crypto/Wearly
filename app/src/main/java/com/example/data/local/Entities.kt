package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clothing_items",
    indices = [
        Index(value = ["category"]),
        Index(value = ["color"]),
        Index(value = ["season"]),
        Index(value = ["occasion"]),
        Index(value = ["isFavorite"]),
        Index(value = ["isArchived"])
    ]
)
data class ClothingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mainPhotoPath: String = "",
    val thumbnailPath: String = "",
    val additionalPhotosCsv: String = "",
    val category: String,
    val subcategory: String,
    val brand: String = "",
    val size: String = "",
    val color: String = "Black",
    val secondaryColors: String = "",
    val pattern: String = "Solid",
    val material: String = "Cotton",
    val season: String = "All Seasons",
    val occasion: String = "Casual",
    val purchasePrice: Double = 0.0,
    val purchaseDate: String = "",
    val purchaseLocation: String = "",
    val condition: String = "Excellent",
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val notes: String = "",
    val dateAdded: Long = System.currentTimeMillis(),
    val lastWornDate: String? = null,
    val wearCount: Int = 0
) {
    val costPerWear: Double
        get() = if (wearCount > 0) purchasePrice / wearCount.toDouble() else purchasePrice

    val additionalPhotoList: List<String>
        get() = additionalPhotosCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(
    tableName = "outfits",
    indices = [
        Index(value = ["occasion"]),
        Index(value = ["season"]),
        Index(value = ["isFavorite"])
    ]
)
data class Outfit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val coverImagePath: String = "",
    val isFavorite: Boolean = false,
    val occasion: String = "Casual",
    val season: String = "All Seasons",
    val colorCombination: String = "",
    val dateCreated: Long = System.currentTimeMillis(),
    val lastWornDate: String? = null,
    val wearCount: Int = 0
)

@Entity(
    tableName = "outfit_items",
    foreignKeys = [
        ForeignKey(
            entity = Outfit::class,
            parentColumns = ["id"],
            childColumns = ["outfitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClothingItem::class,
            parentColumns = ["id"],
            childColumns = ["clothingItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["outfitId"]),
        Index(value = ["clothingItemId"])
    ]
)
data class OutfitItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val outfitId: Long,
    val clothingItemId: Long,
    val slotRole: String = "Top",
    val displayOrder: Int = 0
)

@Entity(
    tableName = "outfit_schedules",
    foreignKeys = [
        ForeignKey(
            entity = Outfit::class,
            parentColumns = ["id"],
            childColumns = ["outfitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dateIso"]),
        Index(value = ["outfitId"])
    ]
)
data class OutfitSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // YYYY-MM-DD
    val outfitId: Long,
    val occasionLabel: String = "",
    val notes: String = "",
    val recurrenceRule: String = "None", // None, Weekly, Monthly
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "08:00"
)

@Entity(
    tableName = "wear_history",
    indices = [
        Index(value = ["dateIso"]),
        Index(value = ["outfitId"]),
        Index(value = ["clothingItemId"])
    ]
)
data class WearHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // YYYY-MM-DD
    val outfitId: Long? = null,
    val clothingItemId: Long? = null,
    val title: String,
    val occasion: String = "Casual",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "wishlist_items",
    indices = [
        Index(value = ["category"]),
        Index(value = ["priority"]),
        Index(value = ["isPurchased"])
    ]
)
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String = "",
    val category: String = "Tops",
    val subcategory: String = "T-shirts",
    val color: String = "Black",
    val estimatedPrice: Double = 0.0,
    val storeName: String = "",
    val priority: String = "Medium", // High, Medium, Low
    val imagePath: String = "",
    val notes: String = "",
    val isPurchased: Boolean = false,
    val purchasedPrice: Double = 0.0,
    val purchasedDate: String? = null,
    val dateAdded: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class Collection(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val seasonTag: String = "All Seasons",
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "collection_items",
    foreignKeys = [
        ForeignKey(
            entity = Collection::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["collectionId"]),
        Index(value = ["clothingItemId"]),
        Index(value = ["outfitId"])
    ]
)
data class CollectionItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val collectionId: Long,
    val clothingItemId: Long? = null,
    val outfitId: Long? = null,
    val dateAdded: Long = System.currentTimeMillis()
)

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val destination: String,
    val departureDate: String, // YYYY-MM-DD
    val returnDate: String, // YYYY-MM-DD
    val tripType: String = "City Break",
    val expectedWeather: String = "Mild & Breezy",
    val isTemplate: Boolean = false,
    val notes: String = "",
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "packing_items",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tripId"]),
        Index(value = ["isPacked"])
    ]
)
data class PackingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val clothingItemId: Long? = null,
    val outfitId: Long? = null,
    val label: String,
    val category: String = "Clothing",
    val quantity: Int = 1,
    val isPacked: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val stylePersona: String = "Editorial Minimalist",
    val topSize: String = "M",
    val bottomSize: String = "30 / M",
    val outerwearSize: String = "M",
    val dressSize: String = "M",
    val shoeSize: String = "40 EU / 8.5 US",
    val favoriteColors: String = "Black, Ivory, Beige, Lavender",
    val preferredStyles: String = "Minimalist, Tailored, Smart Casual",
    val favoriteBrands: String = "",
    val preferredOccasions: String = "Work, Casual, Weekend",
    val clothingPreferences: String = "Natural fabrics, structured silhouettes, versatile neutrals",
    val heightMeasurement: String = "",
    val chestMeasurement: String = "",
    val waistMeasurement: String = "",
    val hipsMeasurement: String = "",
    val inseamMeasurement: String = "",
    val monthlyShoppingBudget: Double = 350.0
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val reminderType: String, // TOMORROW_OUTFIT, UPCOMING_EVENT, PACKING, WISHLIST, WARDROBE_ORG, CUSTOM
    val targetDateIso: String,
    val targetTime: String = "08:00",
    val isEnabled: Boolean = true,
    val relatedEntityId: Long? = null
)

@Entity(tableName = "app_preferences")
data class AppPreferences(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val accentPalette: String = "LAVENDER", // LAVENDER, BEIGE, NOIR
    val currencySymbol: String = "$",
    val currencyCode: String = "USD",
    val measurementUnit: String = "CM", // CM, IN
    val languageLabel: String = "English",
    val notifyTomorrowOutfit: Boolean = true,
    val notifyUpcomingEvents: Boolean = true,
    val notifyPacking: Boolean = true,
    val notifyWishlist: Boolean = false,
    val notifyWardrobeOrganization: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val privateMeasurementsHidden: Boolean = false,
    val isWearlyProSubscribed: Boolean = false,
    val activePlanId: String = "FREE"
)

data class OutfitDetailed(
    val outfit: Outfit,
    val items: List<Pair<OutfitItem, ClothingItem>>
)

data class ScheduledOutfitDetailed(
    val schedule: OutfitSchedule,
    val outfitDetailed: OutfitDetailed
)

data class CollectionDetailed(
    val collection: Collection,
    val clothingItems: List<ClothingItem>,
    val outfits: List<Outfit>
)

data class TripDetailed(
    val trip: Trip,
    val packingItems: List<PackingItem>
)

data class WearlyBackupPayload(
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0",
    val clothingItems: List<ClothingItem> = emptyList(),
    val outfits: List<Outfit> = emptyList(),
    val outfitItems: List<OutfitItem> = emptyList(),
    val outfitSchedules: List<OutfitSchedule> = emptyList(),
    val wearHistory: List<WearHistory> = emptyList(),
    val wishlistItems: List<WishlistItem> = emptyList(),
    val collections: List<Collection> = emptyList(),
    val collectionItems: List<CollectionItem> = emptyList(),
    val trips: List<Trip> = emptyList(),
    val packingItems: List<PackingItem> = emptyList(),
    val userProfile: UserProfile? = null,
    val reminders: List<Reminder> = emptyList(),
    val appPreferences: AppPreferences? = null
)
