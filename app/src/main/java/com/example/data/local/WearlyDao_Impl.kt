package com.example.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.Pair
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WearlyDao_Impl(
  __db: RoomDatabase,
) : WearlyDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfClothingItem: EntityInsertAdapter<ClothingItem>

  private val __insertAdapterOfOutfit: EntityInsertAdapter<Outfit>

  private val __insertAdapterOfOutfitItem: EntityInsertAdapter<OutfitItem>

  private val __insertAdapterOfOutfitSchedule: EntityInsertAdapter<OutfitSchedule>

  private val __insertAdapterOfWearHistory: EntityInsertAdapter<WearHistory>

  private val __insertAdapterOfWishlistItem: EntityInsertAdapter<WishlistItem>

  private val __insertAdapterOfCollection: EntityInsertAdapter<Collection>

  private val __insertAdapterOfCollectionItem: EntityInsertAdapter<CollectionItem>

  private val __insertAdapterOfTrip: EntityInsertAdapter<Trip>

  private val __insertAdapterOfPackingItem: EntityInsertAdapter<PackingItem>

  private val __insertAdapterOfUserProfile: EntityInsertAdapter<UserProfile>

  private val __insertAdapterOfReminder: EntityInsertAdapter<Reminder>

  private val __insertAdapterOfAppPreferences: EntityInsertAdapter<AppPreferences>

  private val __deleteAdapterOfClothingItem: EntityDeleteOrUpdateAdapter<ClothingItem>

  private val __updateAdapterOfClothingItem: EntityDeleteOrUpdateAdapter<ClothingItem>

  private val __updateAdapterOfOutfit: EntityDeleteOrUpdateAdapter<Outfit>

  private val __updateAdapterOfOutfitSchedule: EntityDeleteOrUpdateAdapter<OutfitSchedule>

  private val __updateAdapterOfWishlistItem: EntityDeleteOrUpdateAdapter<WishlistItem>

  private val __updateAdapterOfCollection: EntityDeleteOrUpdateAdapter<Collection>

  private val __updateAdapterOfTrip: EntityDeleteOrUpdateAdapter<Trip>

  private val __updateAdapterOfPackingItem: EntityDeleteOrUpdateAdapter<PackingItem>

  private val __updateAdapterOfReminder: EntityDeleteOrUpdateAdapter<Reminder>
  init {
    this.__db = __db
    this.__insertAdapterOfClothingItem = object : EntityInsertAdapter<ClothingItem>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `clothing_items` (`id`,`name`,`mainPhotoPath`,`thumbnailPath`,`additionalPhotosCsv`,`category`,`subcategory`,`brand`,`size`,`color`,`secondaryColors`,`pattern`,`material`,`season`,`occasion`,`purchasePrice`,`purchaseDate`,`purchaseLocation`,`condition`,`isFavorite`,`isArchived`,`notes`,`dateAdded`,`lastWornDate`,`wearCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ClothingItem) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.mainPhotoPath)
        statement.bindText(4, entity.thumbnailPath)
        statement.bindText(5, entity.additionalPhotosCsv)
        statement.bindText(6, entity.category)
        statement.bindText(7, entity.subcategory)
        statement.bindText(8, entity.brand)
        statement.bindText(9, entity.size)
        statement.bindText(10, entity.color)
        statement.bindText(11, entity.secondaryColors)
        statement.bindText(12, entity.pattern)
        statement.bindText(13, entity.material)
        statement.bindText(14, entity.season)
        statement.bindText(15, entity.occasion)
        statement.bindDouble(16, entity.purchasePrice)
        statement.bindText(17, entity.purchaseDate)
        statement.bindText(18, entity.purchaseLocation)
        statement.bindText(19, entity.condition)
        val _tmp: Int = if (entity.isFavorite) 1 else 0
        statement.bindLong(20, _tmp.toLong())
        val _tmp_1: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(21, _tmp_1.toLong())
        statement.bindText(22, entity.notes)
        statement.bindLong(23, entity.dateAdded)
        val _tmpLastWornDate: String? = entity.lastWornDate
        if (_tmpLastWornDate == null) {
          statement.bindNull(24)
        } else {
          statement.bindText(24, _tmpLastWornDate)
        }
        statement.bindLong(25, entity.wearCount.toLong())
      }
    }
    this.__insertAdapterOfOutfit = object : EntityInsertAdapter<Outfit>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `outfits` (`id`,`title`,`description`,`coverImagePath`,`isFavorite`,`occasion`,`season`,`colorCombination`,`dateCreated`,`lastWornDate`,`wearCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Outfit) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.coverImagePath)
        val _tmp: Int = if (entity.isFavorite) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.occasion)
        statement.bindText(7, entity.season)
        statement.bindText(8, entity.colorCombination)
        statement.bindLong(9, entity.dateCreated)
        val _tmpLastWornDate: String? = entity.lastWornDate
        if (_tmpLastWornDate == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpLastWornDate)
        }
        statement.bindLong(11, entity.wearCount.toLong())
      }
    }
    this.__insertAdapterOfOutfitItem = object : EntityInsertAdapter<OutfitItem>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `outfit_items` (`id`,`outfitId`,`clothingItemId`,`slotRole`,`displayOrder`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OutfitItem) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.outfitId)
        statement.bindLong(3, entity.clothingItemId)
        statement.bindText(4, entity.slotRole)
        statement.bindLong(5, entity.displayOrder.toLong())
      }
    }
    this.__insertAdapterOfOutfitSchedule = object : EntityInsertAdapter<OutfitSchedule>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `outfit_schedules` (`id`,`dateIso`,`outfitId`,`occasionLabel`,`notes`,`recurrenceRule`,`reminderEnabled`,`reminderTime`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OutfitSchedule) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.dateIso)
        statement.bindLong(3, entity.outfitId)
        statement.bindText(4, entity.occasionLabel)
        statement.bindText(5, entity.notes)
        statement.bindText(6, entity.recurrenceRule)
        val _tmp: Int = if (entity.reminderEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindText(8, entity.reminderTime)
      }
    }
    this.__insertAdapterOfWearHistory = object : EntityInsertAdapter<WearHistory>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `wear_history` (`id`,`dateIso`,`outfitId`,`clothingItemId`,`title`,`occasion`,`notes`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WearHistory) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.dateIso)
        val _tmpOutfitId: Long? = entity.outfitId
        if (_tmpOutfitId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpOutfitId)
        }
        val _tmpClothingItemId: Long? = entity.clothingItemId
        if (_tmpClothingItemId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpClothingItemId)
        }
        statement.bindText(5, entity.title)
        statement.bindText(6, entity.occasion)
        statement.bindText(7, entity.notes)
        statement.bindLong(8, entity.timestamp)
      }
    }
    this.__insertAdapterOfWishlistItem = object : EntityInsertAdapter<WishlistItem>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `wishlist_items` (`id`,`name`,`brand`,`category`,`subcategory`,`color`,`estimatedPrice`,`storeName`,`priority`,`imagePath`,`notes`,`isPurchased`,`purchasedPrice`,`purchasedDate`,`dateAdded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WishlistItem) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.brand)
        statement.bindText(4, entity.category)
        statement.bindText(5, entity.subcategory)
        statement.bindText(6, entity.color)
        statement.bindDouble(7, entity.estimatedPrice)
        statement.bindText(8, entity.storeName)
        statement.bindText(9, entity.priority)
        statement.bindText(10, entity.imagePath)
        statement.bindText(11, entity.notes)
        val _tmp: Int = if (entity.isPurchased) 1 else 0
        statement.bindLong(12, _tmp.toLong())
        statement.bindDouble(13, entity.purchasedPrice)
        val _tmpPurchasedDate: String? = entity.purchasedDate
        if (_tmpPurchasedDate == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpPurchasedDate)
        }
        statement.bindLong(15, entity.dateAdded)
      }
    }
    this.__insertAdapterOfCollection = object : EntityInsertAdapter<Collection>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `collections` (`id`,`name`,`description`,`seasonTag`,`dateCreated`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Collection) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.seasonTag)
        statement.bindLong(5, entity.dateCreated)
      }
    }
    this.__insertAdapterOfCollectionItem = object : EntityInsertAdapter<CollectionItem>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `collection_items` (`id`,`collectionId`,`clothingItemId`,`outfitId`,`dateAdded`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CollectionItem) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.collectionId)
        val _tmpClothingItemId: Long? = entity.clothingItemId
        if (_tmpClothingItemId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpClothingItemId)
        }
        val _tmpOutfitId: Long? = entity.outfitId
        if (_tmpOutfitId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpOutfitId)
        }
        statement.bindLong(5, entity.dateAdded)
      }
    }
    this.__insertAdapterOfTrip = object : EntityInsertAdapter<Trip>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `trips` (`id`,`title`,`destination`,`departureDate`,`returnDate`,`tripType`,`expectedWeather`,`isTemplate`,`notes`,`dateCreated`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Trip) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.destination)
        statement.bindText(4, entity.departureDate)
        statement.bindText(5, entity.returnDate)
        statement.bindText(6, entity.tripType)
        statement.bindText(7, entity.expectedWeather)
        val _tmp: Int = if (entity.isTemplate) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindText(9, entity.notes)
        statement.bindLong(10, entity.dateCreated)
      }
    }
    this.__insertAdapterOfPackingItem = object : EntityInsertAdapter<PackingItem>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `packing_items` (`id`,`tripId`,`clothingItemId`,`outfitId`,`label`,`category`,`quantity`,`isPacked`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PackingItem) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.tripId)
        val _tmpClothingItemId: Long? = entity.clothingItemId
        if (_tmpClothingItemId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpClothingItemId)
        }
        val _tmpOutfitId: Long? = entity.outfitId
        if (_tmpOutfitId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpOutfitId)
        }
        statement.bindText(5, entity.label)
        statement.bindText(6, entity.category)
        statement.bindLong(7, entity.quantity.toLong())
        val _tmp: Int = if (entity.isPacked) 1 else 0
        statement.bindLong(8, _tmp.toLong())
      }
    }
    this.__insertAdapterOfUserProfile = object : EntityInsertAdapter<UserProfile>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `user_profile` (`id`,`displayName`,`stylePersona`,`topSize`,`bottomSize`,`outerwearSize`,`dressSize`,`shoeSize`,`favoriteColors`,`preferredStyles`,`favoriteBrands`,`preferredOccasions`,`clothingPreferences`,`heightMeasurement`,`chestMeasurement`,`waistMeasurement`,`hipsMeasurement`,`inseamMeasurement`,`monthlyShoppingBudget`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserProfile) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.displayName)
        statement.bindText(3, entity.stylePersona)
        statement.bindText(4, entity.topSize)
        statement.bindText(5, entity.bottomSize)
        statement.bindText(6, entity.outerwearSize)
        statement.bindText(7, entity.dressSize)
        statement.bindText(8, entity.shoeSize)
        statement.bindText(9, entity.favoriteColors)
        statement.bindText(10, entity.preferredStyles)
        statement.bindText(11, entity.favoriteBrands)
        statement.bindText(12, entity.preferredOccasions)
        statement.bindText(13, entity.clothingPreferences)
        statement.bindText(14, entity.heightMeasurement)
        statement.bindText(15, entity.chestMeasurement)
        statement.bindText(16, entity.waistMeasurement)
        statement.bindText(17, entity.hipsMeasurement)
        statement.bindText(18, entity.inseamMeasurement)
        statement.bindDouble(19, entity.monthlyShoppingBudget)
      }
    }
    this.__insertAdapterOfReminder = object : EntityInsertAdapter<Reminder>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `reminders` (`id`,`title`,`message`,`reminderType`,`targetDateIso`,`targetTime`,`isEnabled`,`relatedEntityId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Reminder) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.message)
        statement.bindText(4, entity.reminderType)
        statement.bindText(5, entity.targetDateIso)
        statement.bindText(6, entity.targetTime)
        val _tmp: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpRelatedEntityId: Long? = entity.relatedEntityId
        if (_tmpRelatedEntityId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpRelatedEntityId)
        }
      }
    }
    this.__insertAdapterOfAppPreferences = object : EntityInsertAdapter<AppPreferences>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `app_preferences` (`id`,`themeMode`,`accentPalette`,`currencySymbol`,`currencyCode`,`measurementUnit`,`languageLabel`,`notifyTomorrowOutfit`,`notifyUpcomingEvents`,`notifyPacking`,`notifyWishlist`,`notifyWardrobeOrganization`,`appLockEnabled`,`appLockPin`,`privateMeasurementsHidden`,`isWearlyProSubscribed`,`activePlanId`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AppPreferences) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.themeMode)
        statement.bindText(3, entity.accentPalette)
        statement.bindText(4, entity.currencySymbol)
        statement.bindText(5, entity.currencyCode)
        statement.bindText(6, entity.measurementUnit)
        statement.bindText(7, entity.languageLabel)
        val _tmp: Int = if (entity.notifyTomorrowOutfit) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        val _tmp_1: Int = if (entity.notifyUpcomingEvents) 1 else 0
        statement.bindLong(9, _tmp_1.toLong())
        val _tmp_2: Int = if (entity.notifyPacking) 1 else 0
        statement.bindLong(10, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.notifyWishlist) 1 else 0
        statement.bindLong(11, _tmp_3.toLong())
        val _tmp_4: Int = if (entity.notifyWardrobeOrganization) 1 else 0
        statement.bindLong(12, _tmp_4.toLong())
        val _tmp_5: Int = if (entity.appLockEnabled) 1 else 0
        statement.bindLong(13, _tmp_5.toLong())
        statement.bindText(14, entity.appLockPin)
        val _tmp_6: Int = if (entity.privateMeasurementsHidden) 1 else 0
        statement.bindLong(15, _tmp_6.toLong())
        val _tmp_7: Int = if (entity.isWearlyProSubscribed) 1 else 0
        statement.bindLong(16, _tmp_7.toLong())
        statement.bindText(17, entity.activePlanId)
      }
    }
    this.__deleteAdapterOfClothingItem = object : EntityDeleteOrUpdateAdapter<ClothingItem>() {
      protected override fun createQuery(): String = "DELETE FROM `clothing_items` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ClothingItem) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfClothingItem = object : EntityDeleteOrUpdateAdapter<ClothingItem>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `clothing_items` SET `id` = ?,`name` = ?,`mainPhotoPath` = ?,`thumbnailPath` = ?,`additionalPhotosCsv` = ?,`category` = ?,`subcategory` = ?,`brand` = ?,`size` = ?,`color` = ?,`secondaryColors` = ?,`pattern` = ?,`material` = ?,`season` = ?,`occasion` = ?,`purchasePrice` = ?,`purchaseDate` = ?,`purchaseLocation` = ?,`condition` = ?,`isFavorite` = ?,`isArchived` = ?,`notes` = ?,`dateAdded` = ?,`lastWornDate` = ?,`wearCount` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ClothingItem) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.mainPhotoPath)
        statement.bindText(4, entity.thumbnailPath)
        statement.bindText(5, entity.additionalPhotosCsv)
        statement.bindText(6, entity.category)
        statement.bindText(7, entity.subcategory)
        statement.bindText(8, entity.brand)
        statement.bindText(9, entity.size)
        statement.bindText(10, entity.color)
        statement.bindText(11, entity.secondaryColors)
        statement.bindText(12, entity.pattern)
        statement.bindText(13, entity.material)
        statement.bindText(14, entity.season)
        statement.bindText(15, entity.occasion)
        statement.bindDouble(16, entity.purchasePrice)
        statement.bindText(17, entity.purchaseDate)
        statement.bindText(18, entity.purchaseLocation)
        statement.bindText(19, entity.condition)
        val _tmp: Int = if (entity.isFavorite) 1 else 0
        statement.bindLong(20, _tmp.toLong())
        val _tmp_1: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(21, _tmp_1.toLong())
        statement.bindText(22, entity.notes)
        statement.bindLong(23, entity.dateAdded)
        val _tmpLastWornDate: String? = entity.lastWornDate
        if (_tmpLastWornDate == null) {
          statement.bindNull(24)
        } else {
          statement.bindText(24, _tmpLastWornDate)
        }
        statement.bindLong(25, entity.wearCount.toLong())
        statement.bindLong(26, entity.id)
      }
    }
    this.__updateAdapterOfOutfit = object : EntityDeleteOrUpdateAdapter<Outfit>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `outfits` SET `id` = ?,`title` = ?,`description` = ?,`coverImagePath` = ?,`isFavorite` = ?,`occasion` = ?,`season` = ?,`colorCombination` = ?,`dateCreated` = ?,`lastWornDate` = ?,`wearCount` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Outfit) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.coverImagePath)
        val _tmp: Int = if (entity.isFavorite) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.occasion)
        statement.bindText(7, entity.season)
        statement.bindText(8, entity.colorCombination)
        statement.bindLong(9, entity.dateCreated)
        val _tmpLastWornDate: String? = entity.lastWornDate
        if (_tmpLastWornDate == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpLastWornDate)
        }
        statement.bindLong(11, entity.wearCount.toLong())
        statement.bindLong(12, entity.id)
      }
    }
    this.__updateAdapterOfOutfitSchedule = object : EntityDeleteOrUpdateAdapter<OutfitSchedule>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `outfit_schedules` SET `id` = ?,`dateIso` = ?,`outfitId` = ?,`occasionLabel` = ?,`notes` = ?,`recurrenceRule` = ?,`reminderEnabled` = ?,`reminderTime` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: OutfitSchedule) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.dateIso)
        statement.bindLong(3, entity.outfitId)
        statement.bindText(4, entity.occasionLabel)
        statement.bindText(5, entity.notes)
        statement.bindText(6, entity.recurrenceRule)
        val _tmp: Int = if (entity.reminderEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindText(8, entity.reminderTime)
        statement.bindLong(9, entity.id)
      }
    }
    this.__updateAdapterOfWishlistItem = object : EntityDeleteOrUpdateAdapter<WishlistItem>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `wishlist_items` SET `id` = ?,`name` = ?,`brand` = ?,`category` = ?,`subcategory` = ?,`color` = ?,`estimatedPrice` = ?,`storeName` = ?,`priority` = ?,`imagePath` = ?,`notes` = ?,`isPurchased` = ?,`purchasedPrice` = ?,`purchasedDate` = ?,`dateAdded` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WishlistItem) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.brand)
        statement.bindText(4, entity.category)
        statement.bindText(5, entity.subcategory)
        statement.bindText(6, entity.color)
        statement.bindDouble(7, entity.estimatedPrice)
        statement.bindText(8, entity.storeName)
        statement.bindText(9, entity.priority)
        statement.bindText(10, entity.imagePath)
        statement.bindText(11, entity.notes)
        val _tmp: Int = if (entity.isPurchased) 1 else 0
        statement.bindLong(12, _tmp.toLong())
        statement.bindDouble(13, entity.purchasedPrice)
        val _tmpPurchasedDate: String? = entity.purchasedDate
        if (_tmpPurchasedDate == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpPurchasedDate)
        }
        statement.bindLong(15, entity.dateAdded)
        statement.bindLong(16, entity.id)
      }
    }
    this.__updateAdapterOfCollection = object : EntityDeleteOrUpdateAdapter<Collection>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `collections` SET `id` = ?,`name` = ?,`description` = ?,`seasonTag` = ?,`dateCreated` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Collection) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.seasonTag)
        statement.bindLong(5, entity.dateCreated)
        statement.bindLong(6, entity.id)
      }
    }
    this.__updateAdapterOfTrip = object : EntityDeleteOrUpdateAdapter<Trip>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `trips` SET `id` = ?,`title` = ?,`destination` = ?,`departureDate` = ?,`returnDate` = ?,`tripType` = ?,`expectedWeather` = ?,`isTemplate` = ?,`notes` = ?,`dateCreated` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Trip) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.destination)
        statement.bindText(4, entity.departureDate)
        statement.bindText(5, entity.returnDate)
        statement.bindText(6, entity.tripType)
        statement.bindText(7, entity.expectedWeather)
        val _tmp: Int = if (entity.isTemplate) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindText(9, entity.notes)
        statement.bindLong(10, entity.dateCreated)
        statement.bindLong(11, entity.id)
      }
    }
    this.__updateAdapterOfPackingItem = object : EntityDeleteOrUpdateAdapter<PackingItem>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `packing_items` SET `id` = ?,`tripId` = ?,`clothingItemId` = ?,`outfitId` = ?,`label` = ?,`category` = ?,`quantity` = ?,`isPacked` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PackingItem) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.tripId)
        val _tmpClothingItemId: Long? = entity.clothingItemId
        if (_tmpClothingItemId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpClothingItemId)
        }
        val _tmpOutfitId: Long? = entity.outfitId
        if (_tmpOutfitId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpOutfitId)
        }
        statement.bindText(5, entity.label)
        statement.bindText(6, entity.category)
        statement.bindLong(7, entity.quantity.toLong())
        val _tmp: Int = if (entity.isPacked) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindLong(9, entity.id)
      }
    }
    this.__updateAdapterOfReminder = object : EntityDeleteOrUpdateAdapter<Reminder>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `reminders` SET `id` = ?,`title` = ?,`message` = ?,`reminderType` = ?,`targetDateIso` = ?,`targetTime` = ?,`isEnabled` = ?,`relatedEntityId` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Reminder) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.message)
        statement.bindText(4, entity.reminderType)
        statement.bindText(5, entity.targetDateIso)
        statement.bindText(6, entity.targetTime)
        val _tmp: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpRelatedEntityId: Long? = entity.relatedEntityId
        if (_tmpRelatedEntityId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpRelatedEntityId)
        }
        statement.bindLong(9, entity.id)
      }
    }
  }

  public override suspend fun insertClothingItem(item: ClothingItem): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfClothingItem.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertClothingItems(items: List<ClothingItem>): List<Long> =
      performSuspending(__db, false, true) { _connection ->
    val _result: List<Long> = __insertAdapterOfClothingItem.insertAndReturnIdsList(_connection,
        items)
    _result
  }

  public override suspend fun insertOutfit(outfit: Outfit): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfOutfit.insertAndReturnId(_connection, outfit)
    _result
  }

  public override suspend fun insertOutfitItems(items: List<OutfitItem>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfOutfitItem.insert(_connection, items)
  }

  public override suspend fun insertSchedule(schedule: OutfitSchedule): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfOutfitSchedule.insertAndReturnId(_connection, schedule)
    _result
  }

  public override suspend fun insertWearHistory(record: WearHistory): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfWearHistory.insertAndReturnId(_connection, record)
    _result
  }

  public override suspend fun insertWishlistItem(item: WishlistItem): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfWishlistItem.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertCollection(collection: Collection): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCollection.insertAndReturnId(_connection, collection)
    _result
  }

  public override suspend fun insertCollectionItem(item: CollectionItem): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCollectionItem.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertTrip(trip: Trip): Long = performSuspending(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfTrip.insertAndReturnId(_connection, trip)
    _result
  }

  public override suspend fun insertPackingItem(item: PackingItem): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfPackingItem.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertPackingItems(items: List<PackingItem>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPackingItem.insert(_connection, items)
  }

  public override suspend fun upsertUserProfile(profile: UserProfile): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUserProfile.insert(_connection, profile)
  }

  public override suspend fun insertReminder(reminder: Reminder): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfReminder.insertAndReturnId(_connection, reminder)
    _result
  }

  public override suspend fun upsertAppPreferences(preferences: AppPreferences): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAppPreferences.insert(_connection, preferences)
  }

  public override suspend fun deleteClothingItem(item: ClothingItem): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfClothingItem.handle(_connection, item)
  }

  public override suspend fun updateClothingItem(item: ClothingItem): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfClothingItem.handle(_connection, item)
  }

  public override suspend fun updateOutfit(outfit: Outfit): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfOutfit.handle(_connection, outfit)
  }

  public override suspend fun updateSchedule(schedule: OutfitSchedule): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfOutfitSchedule.handle(_connection, schedule)
  }

  public override suspend fun updateWishlistItem(item: WishlistItem): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfWishlistItem.handle(_connection, item)
  }

  public override suspend fun updateCollection(collection: Collection): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfCollection.handle(_connection, collection)
  }

  public override suspend fun updateTrip(trip: Trip): Unit = performSuspending(__db, false, true) {
      _connection ->
    __updateAdapterOfTrip.handle(_connection, trip)
  }

  public override suspend fun updatePackingItem(item: PackingItem): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfPackingItem.handle(_connection, item)
  }

  public override suspend fun updateReminder(reminder: Reminder): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfReminder.handle(_connection, reminder)
  }

  public override suspend fun saveOutfitWithItems(outfit: Outfit, items: List<Pair<Long, String>>):
      Long = performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.saveOutfitWithItems(outfit, items)
  }

  public override suspend fun recordOutfitWornTransaction(
    outfitId: Long,
    dateIso: String,
    notes: String,
  ): Boolean = performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.recordOutfitWornTransaction(outfitId, dateIso, notes)
  }

  public override suspend fun recordClothingItemWornTransaction(
    clothingItemId: Long,
    dateIso: String,
    notes: String,
  ): Boolean = performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.recordClothingItemWornTransaction(clothingItemId, dateIso, notes)
  }

  public override suspend fun moveWishlistItemToWardrobeTransaction(
    wishlistId: Long,
    finalPrice: Double,
    purchaseDateIso: String,
  ): Long? = performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.moveWishlistItemToWardrobeTransaction(wishlistId, finalPrice,
        purchaseDateIso)
  }

  public override suspend fun deleteAllUserDataTransaction(): Unit =
      performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.deleteAllUserDataTransaction()
  }

  public override suspend fun restoreFromBackupPayloadTransaction(payload: WearlyBackupPayload):
      Unit = performInTransactionSuspending(__db) {
    super@WearlyDao_Impl.restoreFromBackupPayloadTransaction(payload)
  }

  public override fun observeAllClothingItems(): Flow<List<ClothingItem>> {
    val _sql: String = "SELECT * FROM clothing_items ORDER BY dateAdded DESC"
    return createFlow(__db, false, arrayOf("clothing_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMainPhotoPath: Int = getColumnIndexOrThrow(_stmt, "mainPhotoPath")
        val _columnIndexOfThumbnailPath: Int = getColumnIndexOrThrow(_stmt, "thumbnailPath")
        val _columnIndexOfAdditionalPhotosCsv: Int = getColumnIndexOrThrow(_stmt,
            "additionalPhotosCsv")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfSize: Int = getColumnIndexOrThrow(_stmt, "size")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfSecondaryColors: Int = getColumnIndexOrThrow(_stmt, "secondaryColors")
        val _columnIndexOfPattern: Int = getColumnIndexOrThrow(_stmt, "pattern")
        val _columnIndexOfMaterial: Int = getColumnIndexOrThrow(_stmt, "material")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfPurchasePrice: Int = getColumnIndexOrThrow(_stmt, "purchasePrice")
        val _columnIndexOfPurchaseDate: Int = getColumnIndexOrThrow(_stmt, "purchaseDate")
        val _columnIndexOfPurchaseLocation: Int = getColumnIndexOrThrow(_stmt, "purchaseLocation")
        val _columnIndexOfCondition: Int = getColumnIndexOrThrow(_stmt, "condition")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: MutableList<ClothingItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: ClothingItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMainPhotoPath: String
          _tmpMainPhotoPath = _stmt.getText(_columnIndexOfMainPhotoPath)
          val _tmpThumbnailPath: String
          _tmpThumbnailPath = _stmt.getText(_columnIndexOfThumbnailPath)
          val _tmpAdditionalPhotosCsv: String
          _tmpAdditionalPhotosCsv = _stmt.getText(_columnIndexOfAdditionalPhotosCsv)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpSize: String
          _tmpSize = _stmt.getText(_columnIndexOfSize)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpSecondaryColors: String
          _tmpSecondaryColors = _stmt.getText(_columnIndexOfSecondaryColors)
          val _tmpPattern: String
          _tmpPattern = _stmt.getText(_columnIndexOfPattern)
          val _tmpMaterial: String
          _tmpMaterial = _stmt.getText(_columnIndexOfMaterial)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpPurchasePrice: Double
          _tmpPurchasePrice = _stmt.getDouble(_columnIndexOfPurchasePrice)
          val _tmpPurchaseDate: String
          _tmpPurchaseDate = _stmt.getText(_columnIndexOfPurchaseDate)
          val _tmpPurchaseLocation: String
          _tmpPurchaseLocation = _stmt.getText(_columnIndexOfPurchaseLocation)
          val _tmpCondition: String
          _tmpCondition = _stmt.getText(_columnIndexOfCondition)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsArchived: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp_1 != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _item =
              ClothingItem(_tmpId,_tmpName,_tmpMainPhotoPath,_tmpThumbnailPath,_tmpAdditionalPhotosCsv,_tmpCategory,_tmpSubcategory,_tmpBrand,_tmpSize,_tmpColor,_tmpSecondaryColors,_tmpPattern,_tmpMaterial,_tmpSeason,_tmpOccasion,_tmpPurchasePrice,_tmpPurchaseDate,_tmpPurchaseLocation,_tmpCondition,_tmpIsFavorite,_tmpIsArchived,_tmpNotes,_tmpDateAdded,_tmpLastWornDate,_tmpWearCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllClothingItemsOnce(): List<ClothingItem> {
    val _sql: String = "SELECT * FROM clothing_items ORDER BY dateAdded DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMainPhotoPath: Int = getColumnIndexOrThrow(_stmt, "mainPhotoPath")
        val _columnIndexOfThumbnailPath: Int = getColumnIndexOrThrow(_stmt, "thumbnailPath")
        val _columnIndexOfAdditionalPhotosCsv: Int = getColumnIndexOrThrow(_stmt,
            "additionalPhotosCsv")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfSize: Int = getColumnIndexOrThrow(_stmt, "size")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfSecondaryColors: Int = getColumnIndexOrThrow(_stmt, "secondaryColors")
        val _columnIndexOfPattern: Int = getColumnIndexOrThrow(_stmt, "pattern")
        val _columnIndexOfMaterial: Int = getColumnIndexOrThrow(_stmt, "material")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfPurchasePrice: Int = getColumnIndexOrThrow(_stmt, "purchasePrice")
        val _columnIndexOfPurchaseDate: Int = getColumnIndexOrThrow(_stmt, "purchaseDate")
        val _columnIndexOfPurchaseLocation: Int = getColumnIndexOrThrow(_stmt, "purchaseLocation")
        val _columnIndexOfCondition: Int = getColumnIndexOrThrow(_stmt, "condition")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: MutableList<ClothingItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: ClothingItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMainPhotoPath: String
          _tmpMainPhotoPath = _stmt.getText(_columnIndexOfMainPhotoPath)
          val _tmpThumbnailPath: String
          _tmpThumbnailPath = _stmt.getText(_columnIndexOfThumbnailPath)
          val _tmpAdditionalPhotosCsv: String
          _tmpAdditionalPhotosCsv = _stmt.getText(_columnIndexOfAdditionalPhotosCsv)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpSize: String
          _tmpSize = _stmt.getText(_columnIndexOfSize)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpSecondaryColors: String
          _tmpSecondaryColors = _stmt.getText(_columnIndexOfSecondaryColors)
          val _tmpPattern: String
          _tmpPattern = _stmt.getText(_columnIndexOfPattern)
          val _tmpMaterial: String
          _tmpMaterial = _stmt.getText(_columnIndexOfMaterial)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpPurchasePrice: Double
          _tmpPurchasePrice = _stmt.getDouble(_columnIndexOfPurchasePrice)
          val _tmpPurchaseDate: String
          _tmpPurchaseDate = _stmt.getText(_columnIndexOfPurchaseDate)
          val _tmpPurchaseLocation: String
          _tmpPurchaseLocation = _stmt.getText(_columnIndexOfPurchaseLocation)
          val _tmpCondition: String
          _tmpCondition = _stmt.getText(_columnIndexOfCondition)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsArchived: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp_1 != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _item =
              ClothingItem(_tmpId,_tmpName,_tmpMainPhotoPath,_tmpThumbnailPath,_tmpAdditionalPhotosCsv,_tmpCategory,_tmpSubcategory,_tmpBrand,_tmpSize,_tmpColor,_tmpSecondaryColors,_tmpPattern,_tmpMaterial,_tmpSeason,_tmpOccasion,_tmpPurchasePrice,_tmpPurchaseDate,_tmpPurchaseLocation,_tmpCondition,_tmpIsFavorite,_tmpIsArchived,_tmpNotes,_tmpDateAdded,_tmpLastWornDate,_tmpWearCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getClothingItemById(id: Long): ClothingItem? {
    val _sql: String = "SELECT * FROM clothing_items WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMainPhotoPath: Int = getColumnIndexOrThrow(_stmt, "mainPhotoPath")
        val _columnIndexOfThumbnailPath: Int = getColumnIndexOrThrow(_stmt, "thumbnailPath")
        val _columnIndexOfAdditionalPhotosCsv: Int = getColumnIndexOrThrow(_stmt,
            "additionalPhotosCsv")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfSize: Int = getColumnIndexOrThrow(_stmt, "size")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfSecondaryColors: Int = getColumnIndexOrThrow(_stmt, "secondaryColors")
        val _columnIndexOfPattern: Int = getColumnIndexOrThrow(_stmt, "pattern")
        val _columnIndexOfMaterial: Int = getColumnIndexOrThrow(_stmt, "material")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfPurchasePrice: Int = getColumnIndexOrThrow(_stmt, "purchasePrice")
        val _columnIndexOfPurchaseDate: Int = getColumnIndexOrThrow(_stmt, "purchaseDate")
        val _columnIndexOfPurchaseLocation: Int = getColumnIndexOrThrow(_stmt, "purchaseLocation")
        val _columnIndexOfCondition: Int = getColumnIndexOrThrow(_stmt, "condition")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: ClothingItem?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMainPhotoPath: String
          _tmpMainPhotoPath = _stmt.getText(_columnIndexOfMainPhotoPath)
          val _tmpThumbnailPath: String
          _tmpThumbnailPath = _stmt.getText(_columnIndexOfThumbnailPath)
          val _tmpAdditionalPhotosCsv: String
          _tmpAdditionalPhotosCsv = _stmt.getText(_columnIndexOfAdditionalPhotosCsv)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpSize: String
          _tmpSize = _stmt.getText(_columnIndexOfSize)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpSecondaryColors: String
          _tmpSecondaryColors = _stmt.getText(_columnIndexOfSecondaryColors)
          val _tmpPattern: String
          _tmpPattern = _stmt.getText(_columnIndexOfPattern)
          val _tmpMaterial: String
          _tmpMaterial = _stmt.getText(_columnIndexOfMaterial)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpPurchasePrice: Double
          _tmpPurchasePrice = _stmt.getDouble(_columnIndexOfPurchasePrice)
          val _tmpPurchaseDate: String
          _tmpPurchaseDate = _stmt.getText(_columnIndexOfPurchaseDate)
          val _tmpPurchaseLocation: String
          _tmpPurchaseLocation = _stmt.getText(_columnIndexOfPurchaseLocation)
          val _tmpCondition: String
          _tmpCondition = _stmt.getText(_columnIndexOfCondition)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsArchived: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp_1 != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _result =
              ClothingItem(_tmpId,_tmpName,_tmpMainPhotoPath,_tmpThumbnailPath,_tmpAdditionalPhotosCsv,_tmpCategory,_tmpSubcategory,_tmpBrand,_tmpSize,_tmpColor,_tmpSecondaryColors,_tmpPattern,_tmpMaterial,_tmpSeason,_tmpOccasion,_tmpPurchasePrice,_tmpPurchaseDate,_tmpPurchaseLocation,_tmpCondition,_tmpIsFavorite,_tmpIsArchived,_tmpNotes,_tmpDateAdded,_tmpLastWornDate,_tmpWearCount)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllOutfits(): Flow<List<Outfit>> {
    val _sql: String = "SELECT * FROM outfits ORDER BY dateCreated DESC"
    return createFlow(__db, false, arrayOf("outfits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCoverImagePath: Int = getColumnIndexOrThrow(_stmt, "coverImagePath")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfColorCombination: Int = getColumnIndexOrThrow(_stmt, "colorCombination")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: MutableList<Outfit> = mutableListOf()
        while (_stmt.step()) {
          val _item: Outfit
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCoverImagePath: String
          _tmpCoverImagePath = _stmt.getText(_columnIndexOfCoverImagePath)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpColorCombination: String
          _tmpColorCombination = _stmt.getText(_columnIndexOfColorCombination)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _item =
              Outfit(_tmpId,_tmpTitle,_tmpDescription,_tmpCoverImagePath,_tmpIsFavorite,_tmpOccasion,_tmpSeason,_tmpColorCombination,_tmpDateCreated,_tmpLastWornDate,_tmpWearCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOutfitsOnce(): List<Outfit> {
    val _sql: String = "SELECT * FROM outfits ORDER BY dateCreated DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCoverImagePath: Int = getColumnIndexOrThrow(_stmt, "coverImagePath")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfColorCombination: Int = getColumnIndexOrThrow(_stmt, "colorCombination")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: MutableList<Outfit> = mutableListOf()
        while (_stmt.step()) {
          val _item: Outfit
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCoverImagePath: String
          _tmpCoverImagePath = _stmt.getText(_columnIndexOfCoverImagePath)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpColorCombination: String
          _tmpColorCombination = _stmt.getText(_columnIndexOfColorCombination)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _item =
              Outfit(_tmpId,_tmpTitle,_tmpDescription,_tmpCoverImagePath,_tmpIsFavorite,_tmpOccasion,_tmpSeason,_tmpColorCombination,_tmpDateCreated,_tmpLastWornDate,_tmpWearCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getOutfitById(id: Long): Outfit? {
    val _sql: String = "SELECT * FROM outfits WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCoverImagePath: Int = getColumnIndexOrThrow(_stmt, "coverImagePath")
        val _columnIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "isFavorite")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfSeason: Int = getColumnIndexOrThrow(_stmt, "season")
        val _columnIndexOfColorCombination: Int = getColumnIndexOrThrow(_stmt, "colorCombination")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _columnIndexOfLastWornDate: Int = getColumnIndexOrThrow(_stmt, "lastWornDate")
        val _columnIndexOfWearCount: Int = getColumnIndexOrThrow(_stmt, "wearCount")
        val _result: Outfit?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCoverImagePath: String
          _tmpCoverImagePath = _stmt.getText(_columnIndexOfCoverImagePath)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpSeason: String
          _tmpSeason = _stmt.getText(_columnIndexOfSeason)
          val _tmpColorCombination: String
          _tmpColorCombination = _stmt.getText(_columnIndexOfColorCombination)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          val _tmpLastWornDate: String?
          if (_stmt.isNull(_columnIndexOfLastWornDate)) {
            _tmpLastWornDate = null
          } else {
            _tmpLastWornDate = _stmt.getText(_columnIndexOfLastWornDate)
          }
          val _tmpWearCount: Int
          _tmpWearCount = _stmt.getLong(_columnIndexOfWearCount).toInt()
          _result =
              Outfit(_tmpId,_tmpTitle,_tmpDescription,_tmpCoverImagePath,_tmpIsFavorite,_tmpOccasion,_tmpSeason,_tmpColorCombination,_tmpDateCreated,_tmpLastWornDate,_tmpWearCount)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllOutfitItems(): Flow<List<OutfitItem>> {
    val _sql: String = "SELECT * FROM outfit_items ORDER BY displayOrder ASC"
    return createFlow(__db, false, arrayOf("outfit_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfSlotRole: Int = getColumnIndexOrThrow(_stmt, "slotRole")
        val _columnIndexOfDisplayOrder: Int = getColumnIndexOrThrow(_stmt, "displayOrder")
        val _result: MutableList<OutfitItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: OutfitItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOutfitId: Long
          _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          val _tmpClothingItemId: Long
          _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          val _tmpSlotRole: String
          _tmpSlotRole = _stmt.getText(_columnIndexOfSlotRole)
          val _tmpDisplayOrder: Int
          _tmpDisplayOrder = _stmt.getLong(_columnIndexOfDisplayOrder).toInt()
          _item = OutfitItem(_tmpId,_tmpOutfitId,_tmpClothingItemId,_tmpSlotRole,_tmpDisplayOrder)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOutfitItemsOnce(): List<OutfitItem> {
    val _sql: String = "SELECT * FROM outfit_items ORDER BY displayOrder ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfSlotRole: Int = getColumnIndexOrThrow(_stmt, "slotRole")
        val _columnIndexOfDisplayOrder: Int = getColumnIndexOrThrow(_stmt, "displayOrder")
        val _result: MutableList<OutfitItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: OutfitItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOutfitId: Long
          _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          val _tmpClothingItemId: Long
          _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          val _tmpSlotRole: String
          _tmpSlotRole = _stmt.getText(_columnIndexOfSlotRole)
          val _tmpDisplayOrder: Int
          _tmpDisplayOrder = _stmt.getLong(_columnIndexOfDisplayOrder).toInt()
          _item = OutfitItem(_tmpId,_tmpOutfitId,_tmpClothingItemId,_tmpSlotRole,_tmpDisplayOrder)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getOutfitItemsForOutfit(outfitId: Long): List<OutfitItem> {
    val _sql: String = "SELECT * FROM outfit_items WHERE outfitId = ? ORDER BY displayOrder ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, outfitId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfSlotRole: Int = getColumnIndexOrThrow(_stmt, "slotRole")
        val _columnIndexOfDisplayOrder: Int = getColumnIndexOrThrow(_stmt, "displayOrder")
        val _result: MutableList<OutfitItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: OutfitItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOutfitId: Long
          _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          val _tmpClothingItemId: Long
          _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          val _tmpSlotRole: String
          _tmpSlotRole = _stmt.getText(_columnIndexOfSlotRole)
          val _tmpDisplayOrder: Int
          _tmpDisplayOrder = _stmt.getLong(_columnIndexOfDisplayOrder).toInt()
          _item = OutfitItem(_tmpId,_tmpOutfitId,_tmpClothingItemId,_tmpSlotRole,_tmpDisplayOrder)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllSchedules(): Flow<List<OutfitSchedule>> {
    val _sql: String = "SELECT * FROM outfit_schedules ORDER BY dateIso ASC"
    return createFlow(__db, false, arrayOf("outfit_schedules")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfOccasionLabel: Int = getColumnIndexOrThrow(_stmt, "occasionLabel")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfRecurrenceRule: Int = getColumnIndexOrThrow(_stmt, "recurrenceRule")
        val _columnIndexOfReminderEnabled: Int = getColumnIndexOrThrow(_stmt, "reminderEnabled")
        val _columnIndexOfReminderTime: Int = getColumnIndexOrThrow(_stmt, "reminderTime")
        val _result: MutableList<OutfitSchedule> = mutableListOf()
        while (_stmt.step()) {
          val _item: OutfitSchedule
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long
          _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          val _tmpOccasionLabel: String
          _tmpOccasionLabel = _stmt.getText(_columnIndexOfOccasionLabel)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpRecurrenceRule: String
          _tmpRecurrenceRule = _stmt.getText(_columnIndexOfRecurrenceRule)
          val _tmpReminderEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfReminderEnabled).toInt()
          _tmpReminderEnabled = _tmp != 0
          val _tmpReminderTime: String
          _tmpReminderTime = _stmt.getText(_columnIndexOfReminderTime)
          _item =
              OutfitSchedule(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpOccasionLabel,_tmpNotes,_tmpRecurrenceRule,_tmpReminderEnabled,_tmpReminderTime)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSchedulesOnce(): List<OutfitSchedule> {
    val _sql: String = "SELECT * FROM outfit_schedules ORDER BY dateIso ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfOccasionLabel: Int = getColumnIndexOrThrow(_stmt, "occasionLabel")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfRecurrenceRule: Int = getColumnIndexOrThrow(_stmt, "recurrenceRule")
        val _columnIndexOfReminderEnabled: Int = getColumnIndexOrThrow(_stmt, "reminderEnabled")
        val _columnIndexOfReminderTime: Int = getColumnIndexOrThrow(_stmt, "reminderTime")
        val _result: MutableList<OutfitSchedule> = mutableListOf()
        while (_stmt.step()) {
          val _item: OutfitSchedule
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long
          _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          val _tmpOccasionLabel: String
          _tmpOccasionLabel = _stmt.getText(_columnIndexOfOccasionLabel)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpRecurrenceRule: String
          _tmpRecurrenceRule = _stmt.getText(_columnIndexOfRecurrenceRule)
          val _tmpReminderEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfReminderEnabled).toInt()
          _tmpReminderEnabled = _tmp != 0
          val _tmpReminderTime: String
          _tmpReminderTime = _stmt.getText(_columnIndexOfReminderTime)
          _item =
              OutfitSchedule(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpOccasionLabel,_tmpNotes,_tmpRecurrenceRule,_tmpReminderEnabled,_tmpReminderTime)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllWearHistory(): Flow<List<WearHistory>> {
    val _sql: String = "SELECT * FROM wear_history ORDER BY dateIso DESC, timestamp DESC"
    return createFlow(__db, false, arrayOf("wear_history")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<WearHistory> = mutableListOf()
        while (_stmt.step()) {
          val _item: WearHistory
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              WearHistory(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpClothingItemId,_tmpTitle,_tmpOccasion,_tmpNotes,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllWearHistoryOnce(): List<WearHistory> {
    val _sql: String = "SELECT * FROM wear_history ORDER BY dateIso DESC, timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<WearHistory> = mutableListOf()
        while (_stmt.step()) {
          val _item: WearHistory
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              WearHistory(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpClothingItemId,_tmpTitle,_tmpOccasion,_tmpNotes,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findOutfitWearRecordOnDate(dateIso: String, outfitId: Long):
      WearHistory? {
    val _sql: String = "SELECT * FROM wear_history WHERE dateIso = ? AND outfitId = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, dateIso)
        _argIndex = 2
        _stmt.bindLong(_argIndex, outfitId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: WearHistory?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _result =
              WearHistory(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpClothingItemId,_tmpTitle,_tmpOccasion,_tmpNotes,_tmpTimestamp)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findSingleItemWearRecordOnDate(dateIso: String, clothingItemId: Long):
      WearHistory? {
    val _sql: String =
        "SELECT * FROM wear_history WHERE dateIso = ? AND clothingItemId = ? AND outfitId IS NULL LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, dateIso)
        _argIndex = 2
        _stmt.bindLong(_argIndex, clothingItemId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateIso: Int = getColumnIndexOrThrow(_stmt, "dateIso")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfOccasion: Int = getColumnIndexOrThrow(_stmt, "occasion")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: WearHistory?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateIso: String
          _tmpDateIso = _stmt.getText(_columnIndexOfDateIso)
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpOccasion: String
          _tmpOccasion = _stmt.getText(_columnIndexOfOccasion)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _result =
              WearHistory(_tmpId,_tmpDateIso,_tmpOutfitId,_tmpClothingItemId,_tmpTitle,_tmpOccasion,_tmpNotes,_tmpTimestamp)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllWishlistItems(): Flow<List<WishlistItem>> {
    val _sql: String = "SELECT * FROM wishlist_items ORDER BY isPurchased ASC, dateAdded DESC"
    return createFlow(__db, false, arrayOf("wishlist_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfEstimatedPrice: Int = getColumnIndexOrThrow(_stmt, "estimatedPrice")
        val _columnIndexOfStoreName: Int = getColumnIndexOrThrow(_stmt, "storeName")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfIsPurchased: Int = getColumnIndexOrThrow(_stmt, "isPurchased")
        val _columnIndexOfPurchasedPrice: Int = getColumnIndexOrThrow(_stmt, "purchasedPrice")
        val _columnIndexOfPurchasedDate: Int = getColumnIndexOrThrow(_stmt, "purchasedDate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _result: MutableList<WishlistItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: WishlistItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpEstimatedPrice: Double
          _tmpEstimatedPrice = _stmt.getDouble(_columnIndexOfEstimatedPrice)
          val _tmpStoreName: String
          _tmpStoreName = _stmt.getText(_columnIndexOfStoreName)
          val _tmpPriority: String
          _tmpPriority = _stmt.getText(_columnIndexOfPriority)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpIsPurchased: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPurchased).toInt()
          _tmpIsPurchased = _tmp != 0
          val _tmpPurchasedPrice: Double
          _tmpPurchasedPrice = _stmt.getDouble(_columnIndexOfPurchasedPrice)
          val _tmpPurchasedDate: String?
          if (_stmt.isNull(_columnIndexOfPurchasedDate)) {
            _tmpPurchasedDate = null
          } else {
            _tmpPurchasedDate = _stmt.getText(_columnIndexOfPurchasedDate)
          }
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          _item =
              WishlistItem(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSubcategory,_tmpColor,_tmpEstimatedPrice,_tmpStoreName,_tmpPriority,_tmpImagePath,_tmpNotes,_tmpIsPurchased,_tmpPurchasedPrice,_tmpPurchasedDate,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllWishlistItemsOnce(): List<WishlistItem> {
    val _sql: String = "SELECT * FROM wishlist_items ORDER BY dateAdded DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfEstimatedPrice: Int = getColumnIndexOrThrow(_stmt, "estimatedPrice")
        val _columnIndexOfStoreName: Int = getColumnIndexOrThrow(_stmt, "storeName")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfIsPurchased: Int = getColumnIndexOrThrow(_stmt, "isPurchased")
        val _columnIndexOfPurchasedPrice: Int = getColumnIndexOrThrow(_stmt, "purchasedPrice")
        val _columnIndexOfPurchasedDate: Int = getColumnIndexOrThrow(_stmt, "purchasedDate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _result: MutableList<WishlistItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: WishlistItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpEstimatedPrice: Double
          _tmpEstimatedPrice = _stmt.getDouble(_columnIndexOfEstimatedPrice)
          val _tmpStoreName: String
          _tmpStoreName = _stmt.getText(_columnIndexOfStoreName)
          val _tmpPriority: String
          _tmpPriority = _stmt.getText(_columnIndexOfPriority)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpIsPurchased: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPurchased).toInt()
          _tmpIsPurchased = _tmp != 0
          val _tmpPurchasedPrice: Double
          _tmpPurchasedPrice = _stmt.getDouble(_columnIndexOfPurchasedPrice)
          val _tmpPurchasedDate: String?
          if (_stmt.isNull(_columnIndexOfPurchasedDate)) {
            _tmpPurchasedDate = null
          } else {
            _tmpPurchasedDate = _stmt.getText(_columnIndexOfPurchasedDate)
          }
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          _item =
              WishlistItem(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSubcategory,_tmpColor,_tmpEstimatedPrice,_tmpStoreName,_tmpPriority,_tmpImagePath,_tmpNotes,_tmpIsPurchased,_tmpPurchasedPrice,_tmpPurchasedDate,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getWishlistItemById(id: Long): WishlistItem? {
    val _sql: String = "SELECT * FROM wishlist_items WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSubcategory: Int = getColumnIndexOrThrow(_stmt, "subcategory")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfEstimatedPrice: Int = getColumnIndexOrThrow(_stmt, "estimatedPrice")
        val _columnIndexOfStoreName: Int = getColumnIndexOrThrow(_stmt, "storeName")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfIsPurchased: Int = getColumnIndexOrThrow(_stmt, "isPurchased")
        val _columnIndexOfPurchasedPrice: Int = getColumnIndexOrThrow(_stmt, "purchasedPrice")
        val _columnIndexOfPurchasedDate: Int = getColumnIndexOrThrow(_stmt, "purchasedDate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _result: WishlistItem?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSubcategory: String
          _tmpSubcategory = _stmt.getText(_columnIndexOfSubcategory)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpEstimatedPrice: Double
          _tmpEstimatedPrice = _stmt.getDouble(_columnIndexOfEstimatedPrice)
          val _tmpStoreName: String
          _tmpStoreName = _stmt.getText(_columnIndexOfStoreName)
          val _tmpPriority: String
          _tmpPriority = _stmt.getText(_columnIndexOfPriority)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpIsPurchased: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPurchased).toInt()
          _tmpIsPurchased = _tmp != 0
          val _tmpPurchasedPrice: Double
          _tmpPurchasedPrice = _stmt.getDouble(_columnIndexOfPurchasedPrice)
          val _tmpPurchasedDate: String?
          if (_stmt.isNull(_columnIndexOfPurchasedDate)) {
            _tmpPurchasedDate = null
          } else {
            _tmpPurchasedDate = _stmt.getText(_columnIndexOfPurchasedDate)
          }
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          _result =
              WishlistItem(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSubcategory,_tmpColor,_tmpEstimatedPrice,_tmpStoreName,_tmpPriority,_tmpImagePath,_tmpNotes,_tmpIsPurchased,_tmpPurchasedPrice,_tmpPurchasedDate,_tmpDateAdded)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllCollections(): Flow<List<Collection>> {
    val _sql: String = "SELECT * FROM collections ORDER BY dateCreated ASC"
    return createFlow(__db, false, arrayOf("collections")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfSeasonTag: Int = getColumnIndexOrThrow(_stmt, "seasonTag")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _result: MutableList<Collection> = mutableListOf()
        while (_stmt.step()) {
          val _item: Collection
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpSeasonTag: String
          _tmpSeasonTag = _stmt.getText(_columnIndexOfSeasonTag)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          _item = Collection(_tmpId,_tmpName,_tmpDescription,_tmpSeasonTag,_tmpDateCreated)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCollectionsOnce(): List<Collection> {
    val _sql: String = "SELECT * FROM collections ORDER BY dateCreated ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfSeasonTag: Int = getColumnIndexOrThrow(_stmt, "seasonTag")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _result: MutableList<Collection> = mutableListOf()
        while (_stmt.step()) {
          val _item: Collection
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpSeasonTag: String
          _tmpSeasonTag = _stmt.getText(_columnIndexOfSeasonTag)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          _item = Collection(_tmpId,_tmpName,_tmpDescription,_tmpSeasonTag,_tmpDateCreated)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllCollectionItems(): Flow<List<CollectionItem>> {
    val _sql: String = "SELECT * FROM collection_items ORDER BY dateAdded DESC"
    return createFlow(__db, false, arrayOf("collection_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCollectionId: Int = getColumnIndexOrThrow(_stmt, "collectionId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _result: MutableList<CollectionItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: CollectionItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCollectionId: Long
          _tmpCollectionId = _stmt.getLong(_columnIndexOfCollectionId)
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          _item =
              CollectionItem(_tmpId,_tmpCollectionId,_tmpClothingItemId,_tmpOutfitId,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCollectionItemsOnce(): List<CollectionItem> {
    val _sql: String = "SELECT * FROM collection_items ORDER BY dateAdded DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCollectionId: Int = getColumnIndexOrThrow(_stmt, "collectionId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _result: MutableList<CollectionItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: CollectionItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCollectionId: Long
          _tmpCollectionId = _stmt.getLong(_columnIndexOfCollectionId)
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          _item =
              CollectionItem(_tmpId,_tmpCollectionId,_tmpClothingItemId,_tmpOutfitId,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllTrips(): Flow<List<Trip>> {
    val _sql: String = "SELECT * FROM trips ORDER BY departureDate ASC"
    return createFlow(__db, false, arrayOf("trips")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDestination: Int = getColumnIndexOrThrow(_stmt, "destination")
        val _columnIndexOfDepartureDate: Int = getColumnIndexOrThrow(_stmt, "departureDate")
        val _columnIndexOfReturnDate: Int = getColumnIndexOrThrow(_stmt, "returnDate")
        val _columnIndexOfTripType: Int = getColumnIndexOrThrow(_stmt, "tripType")
        val _columnIndexOfExpectedWeather: Int = getColumnIndexOrThrow(_stmt, "expectedWeather")
        val _columnIndexOfIsTemplate: Int = getColumnIndexOrThrow(_stmt, "isTemplate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _result: MutableList<Trip> = mutableListOf()
        while (_stmt.step()) {
          val _item: Trip
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDestination: String
          _tmpDestination = _stmt.getText(_columnIndexOfDestination)
          val _tmpDepartureDate: String
          _tmpDepartureDate = _stmt.getText(_columnIndexOfDepartureDate)
          val _tmpReturnDate: String
          _tmpReturnDate = _stmt.getText(_columnIndexOfReturnDate)
          val _tmpTripType: String
          _tmpTripType = _stmt.getText(_columnIndexOfTripType)
          val _tmpExpectedWeather: String
          _tmpExpectedWeather = _stmt.getText(_columnIndexOfExpectedWeather)
          val _tmpIsTemplate: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsTemplate).toInt()
          _tmpIsTemplate = _tmp != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          _item =
              Trip(_tmpId,_tmpTitle,_tmpDestination,_tmpDepartureDate,_tmpReturnDate,_tmpTripType,_tmpExpectedWeather,_tmpIsTemplate,_tmpNotes,_tmpDateCreated)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTripsOnce(): List<Trip> {
    val _sql: String = "SELECT * FROM trips ORDER BY departureDate ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDestination: Int = getColumnIndexOrThrow(_stmt, "destination")
        val _columnIndexOfDepartureDate: Int = getColumnIndexOrThrow(_stmt, "departureDate")
        val _columnIndexOfReturnDate: Int = getColumnIndexOrThrow(_stmt, "returnDate")
        val _columnIndexOfTripType: Int = getColumnIndexOrThrow(_stmt, "tripType")
        val _columnIndexOfExpectedWeather: Int = getColumnIndexOrThrow(_stmt, "expectedWeather")
        val _columnIndexOfIsTemplate: Int = getColumnIndexOrThrow(_stmt, "isTemplate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _result: MutableList<Trip> = mutableListOf()
        while (_stmt.step()) {
          val _item: Trip
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDestination: String
          _tmpDestination = _stmt.getText(_columnIndexOfDestination)
          val _tmpDepartureDate: String
          _tmpDepartureDate = _stmt.getText(_columnIndexOfDepartureDate)
          val _tmpReturnDate: String
          _tmpReturnDate = _stmt.getText(_columnIndexOfReturnDate)
          val _tmpTripType: String
          _tmpTripType = _stmt.getText(_columnIndexOfTripType)
          val _tmpExpectedWeather: String
          _tmpExpectedWeather = _stmt.getText(_columnIndexOfExpectedWeather)
          val _tmpIsTemplate: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsTemplate).toInt()
          _tmpIsTemplate = _tmp != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          _item =
              Trip(_tmpId,_tmpTitle,_tmpDestination,_tmpDepartureDate,_tmpReturnDate,_tmpTripType,_tmpExpectedWeather,_tmpIsTemplate,_tmpNotes,_tmpDateCreated)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTripById(tripId: Long): Trip? {
    val _sql: String = "SELECT * FROM trips WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, tripId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDestination: Int = getColumnIndexOrThrow(_stmt, "destination")
        val _columnIndexOfDepartureDate: Int = getColumnIndexOrThrow(_stmt, "departureDate")
        val _columnIndexOfReturnDate: Int = getColumnIndexOrThrow(_stmt, "returnDate")
        val _columnIndexOfTripType: Int = getColumnIndexOrThrow(_stmt, "tripType")
        val _columnIndexOfExpectedWeather: Int = getColumnIndexOrThrow(_stmt, "expectedWeather")
        val _columnIndexOfIsTemplate: Int = getColumnIndexOrThrow(_stmt, "isTemplate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDateCreated: Int = getColumnIndexOrThrow(_stmt, "dateCreated")
        val _result: Trip?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDestination: String
          _tmpDestination = _stmt.getText(_columnIndexOfDestination)
          val _tmpDepartureDate: String
          _tmpDepartureDate = _stmt.getText(_columnIndexOfDepartureDate)
          val _tmpReturnDate: String
          _tmpReturnDate = _stmt.getText(_columnIndexOfReturnDate)
          val _tmpTripType: String
          _tmpTripType = _stmt.getText(_columnIndexOfTripType)
          val _tmpExpectedWeather: String
          _tmpExpectedWeather = _stmt.getText(_columnIndexOfExpectedWeather)
          val _tmpIsTemplate: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsTemplate).toInt()
          _tmpIsTemplate = _tmp != 0
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpDateCreated: Long
          _tmpDateCreated = _stmt.getLong(_columnIndexOfDateCreated)
          _result =
              Trip(_tmpId,_tmpTitle,_tmpDestination,_tmpDepartureDate,_tmpReturnDate,_tmpTripType,_tmpExpectedWeather,_tmpIsTemplate,_tmpNotes,_tmpDateCreated)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllPackingItems(): Flow<List<PackingItem>> {
    val _sql: String = "SELECT * FROM packing_items ORDER BY isPacked ASC, id ASC"
    return createFlow(__db, false, arrayOf("packing_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTripId: Int = getColumnIndexOrThrow(_stmt, "tripId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _columnIndexOfIsPacked: Int = getColumnIndexOrThrow(_stmt, "isPacked")
        val _result: MutableList<PackingItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: PackingItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTripId: Long
          _tmpTripId = _stmt.getLong(_columnIndexOfTripId)
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpIsPacked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPacked).toInt()
          _tmpIsPacked = _tmp != 0
          _item =
              PackingItem(_tmpId,_tmpTripId,_tmpClothingItemId,_tmpOutfitId,_tmpLabel,_tmpCategory,_tmpQuantity,_tmpIsPacked)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllPackingItemsOnce(): List<PackingItem> {
    val _sql: String = "SELECT * FROM packing_items ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTripId: Int = getColumnIndexOrThrow(_stmt, "tripId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _columnIndexOfIsPacked: Int = getColumnIndexOrThrow(_stmt, "isPacked")
        val _result: MutableList<PackingItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: PackingItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTripId: Long
          _tmpTripId = _stmt.getLong(_columnIndexOfTripId)
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpIsPacked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPacked).toInt()
          _tmpIsPacked = _tmp != 0
          _item =
              PackingItem(_tmpId,_tmpTripId,_tmpClothingItemId,_tmpOutfitId,_tmpLabel,_tmpCategory,_tmpQuantity,_tmpIsPacked)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPackingItemsForTrip(tripId: Long): List<PackingItem> {
    val _sql: String = "SELECT * FROM packing_items WHERE tripId = ? ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, tripId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTripId: Int = getColumnIndexOrThrow(_stmt, "tripId")
        val _columnIndexOfClothingItemId: Int = getColumnIndexOrThrow(_stmt, "clothingItemId")
        val _columnIndexOfOutfitId: Int = getColumnIndexOrThrow(_stmt, "outfitId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _columnIndexOfIsPacked: Int = getColumnIndexOrThrow(_stmt, "isPacked")
        val _result: MutableList<PackingItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: PackingItem
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTripId: Long
          _tmpTripId = _stmt.getLong(_columnIndexOfTripId)
          val _tmpClothingItemId: Long?
          if (_stmt.isNull(_columnIndexOfClothingItemId)) {
            _tmpClothingItemId = null
          } else {
            _tmpClothingItemId = _stmt.getLong(_columnIndexOfClothingItemId)
          }
          val _tmpOutfitId: Long?
          if (_stmt.isNull(_columnIndexOfOutfitId)) {
            _tmpOutfitId = null
          } else {
            _tmpOutfitId = _stmt.getLong(_columnIndexOfOutfitId)
          }
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpIsPacked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPacked).toInt()
          _tmpIsPacked = _tmp != 0
          _item =
              PackingItem(_tmpId,_tmpTripId,_tmpClothingItemId,_tmpOutfitId,_tmpLabel,_tmpCategory,_tmpQuantity,_tmpIsPacked)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUserProfile(): Flow<UserProfile?> {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("user_profile")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfStylePersona: Int = getColumnIndexOrThrow(_stmt, "stylePersona")
        val _columnIndexOfTopSize: Int = getColumnIndexOrThrow(_stmt, "topSize")
        val _columnIndexOfBottomSize: Int = getColumnIndexOrThrow(_stmt, "bottomSize")
        val _columnIndexOfOuterwearSize: Int = getColumnIndexOrThrow(_stmt, "outerwearSize")
        val _columnIndexOfDressSize: Int = getColumnIndexOrThrow(_stmt, "dressSize")
        val _columnIndexOfShoeSize: Int = getColumnIndexOrThrow(_stmt, "shoeSize")
        val _columnIndexOfFavoriteColors: Int = getColumnIndexOrThrow(_stmt, "favoriteColors")
        val _columnIndexOfPreferredStyles: Int = getColumnIndexOrThrow(_stmt, "preferredStyles")
        val _columnIndexOfFavoriteBrands: Int = getColumnIndexOrThrow(_stmt, "favoriteBrands")
        val _columnIndexOfPreferredOccasions: Int = getColumnIndexOrThrow(_stmt,
            "preferredOccasions")
        val _columnIndexOfClothingPreferences: Int = getColumnIndexOrThrow(_stmt,
            "clothingPreferences")
        val _columnIndexOfHeightMeasurement: Int = getColumnIndexOrThrow(_stmt, "heightMeasurement")
        val _columnIndexOfChestMeasurement: Int = getColumnIndexOrThrow(_stmt, "chestMeasurement")
        val _columnIndexOfWaistMeasurement: Int = getColumnIndexOrThrow(_stmt, "waistMeasurement")
        val _columnIndexOfHipsMeasurement: Int = getColumnIndexOrThrow(_stmt, "hipsMeasurement")
        val _columnIndexOfInseamMeasurement: Int = getColumnIndexOrThrow(_stmt, "inseamMeasurement")
        val _columnIndexOfMonthlyShoppingBudget: Int = getColumnIndexOrThrow(_stmt,
            "monthlyShoppingBudget")
        val _result: UserProfile?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpStylePersona: String
          _tmpStylePersona = _stmt.getText(_columnIndexOfStylePersona)
          val _tmpTopSize: String
          _tmpTopSize = _stmt.getText(_columnIndexOfTopSize)
          val _tmpBottomSize: String
          _tmpBottomSize = _stmt.getText(_columnIndexOfBottomSize)
          val _tmpOuterwearSize: String
          _tmpOuterwearSize = _stmt.getText(_columnIndexOfOuterwearSize)
          val _tmpDressSize: String
          _tmpDressSize = _stmt.getText(_columnIndexOfDressSize)
          val _tmpShoeSize: String
          _tmpShoeSize = _stmt.getText(_columnIndexOfShoeSize)
          val _tmpFavoriteColors: String
          _tmpFavoriteColors = _stmt.getText(_columnIndexOfFavoriteColors)
          val _tmpPreferredStyles: String
          _tmpPreferredStyles = _stmt.getText(_columnIndexOfPreferredStyles)
          val _tmpFavoriteBrands: String
          _tmpFavoriteBrands = _stmt.getText(_columnIndexOfFavoriteBrands)
          val _tmpPreferredOccasions: String
          _tmpPreferredOccasions = _stmt.getText(_columnIndexOfPreferredOccasions)
          val _tmpClothingPreferences: String
          _tmpClothingPreferences = _stmt.getText(_columnIndexOfClothingPreferences)
          val _tmpHeightMeasurement: String
          _tmpHeightMeasurement = _stmt.getText(_columnIndexOfHeightMeasurement)
          val _tmpChestMeasurement: String
          _tmpChestMeasurement = _stmt.getText(_columnIndexOfChestMeasurement)
          val _tmpWaistMeasurement: String
          _tmpWaistMeasurement = _stmt.getText(_columnIndexOfWaistMeasurement)
          val _tmpHipsMeasurement: String
          _tmpHipsMeasurement = _stmt.getText(_columnIndexOfHipsMeasurement)
          val _tmpInseamMeasurement: String
          _tmpInseamMeasurement = _stmt.getText(_columnIndexOfInseamMeasurement)
          val _tmpMonthlyShoppingBudget: Double
          _tmpMonthlyShoppingBudget = _stmt.getDouble(_columnIndexOfMonthlyShoppingBudget)
          _result =
              UserProfile(_tmpId,_tmpDisplayName,_tmpStylePersona,_tmpTopSize,_tmpBottomSize,_tmpOuterwearSize,_tmpDressSize,_tmpShoeSize,_tmpFavoriteColors,_tmpPreferredStyles,_tmpFavoriteBrands,_tmpPreferredOccasions,_tmpClothingPreferences,_tmpHeightMeasurement,_tmpChestMeasurement,_tmpWaistMeasurement,_tmpHipsMeasurement,_tmpInseamMeasurement,_tmpMonthlyShoppingBudget)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUserProfileOnce(): UserProfile? {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfStylePersona: Int = getColumnIndexOrThrow(_stmt, "stylePersona")
        val _columnIndexOfTopSize: Int = getColumnIndexOrThrow(_stmt, "topSize")
        val _columnIndexOfBottomSize: Int = getColumnIndexOrThrow(_stmt, "bottomSize")
        val _columnIndexOfOuterwearSize: Int = getColumnIndexOrThrow(_stmt, "outerwearSize")
        val _columnIndexOfDressSize: Int = getColumnIndexOrThrow(_stmt, "dressSize")
        val _columnIndexOfShoeSize: Int = getColumnIndexOrThrow(_stmt, "shoeSize")
        val _columnIndexOfFavoriteColors: Int = getColumnIndexOrThrow(_stmt, "favoriteColors")
        val _columnIndexOfPreferredStyles: Int = getColumnIndexOrThrow(_stmt, "preferredStyles")
        val _columnIndexOfFavoriteBrands: Int = getColumnIndexOrThrow(_stmt, "favoriteBrands")
        val _columnIndexOfPreferredOccasions: Int = getColumnIndexOrThrow(_stmt,
            "preferredOccasions")
        val _columnIndexOfClothingPreferences: Int = getColumnIndexOrThrow(_stmt,
            "clothingPreferences")
        val _columnIndexOfHeightMeasurement: Int = getColumnIndexOrThrow(_stmt, "heightMeasurement")
        val _columnIndexOfChestMeasurement: Int = getColumnIndexOrThrow(_stmt, "chestMeasurement")
        val _columnIndexOfWaistMeasurement: Int = getColumnIndexOrThrow(_stmt, "waistMeasurement")
        val _columnIndexOfHipsMeasurement: Int = getColumnIndexOrThrow(_stmt, "hipsMeasurement")
        val _columnIndexOfInseamMeasurement: Int = getColumnIndexOrThrow(_stmt, "inseamMeasurement")
        val _columnIndexOfMonthlyShoppingBudget: Int = getColumnIndexOrThrow(_stmt,
            "monthlyShoppingBudget")
        val _result: UserProfile?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpStylePersona: String
          _tmpStylePersona = _stmt.getText(_columnIndexOfStylePersona)
          val _tmpTopSize: String
          _tmpTopSize = _stmt.getText(_columnIndexOfTopSize)
          val _tmpBottomSize: String
          _tmpBottomSize = _stmt.getText(_columnIndexOfBottomSize)
          val _tmpOuterwearSize: String
          _tmpOuterwearSize = _stmt.getText(_columnIndexOfOuterwearSize)
          val _tmpDressSize: String
          _tmpDressSize = _stmt.getText(_columnIndexOfDressSize)
          val _tmpShoeSize: String
          _tmpShoeSize = _stmt.getText(_columnIndexOfShoeSize)
          val _tmpFavoriteColors: String
          _tmpFavoriteColors = _stmt.getText(_columnIndexOfFavoriteColors)
          val _tmpPreferredStyles: String
          _tmpPreferredStyles = _stmt.getText(_columnIndexOfPreferredStyles)
          val _tmpFavoriteBrands: String
          _tmpFavoriteBrands = _stmt.getText(_columnIndexOfFavoriteBrands)
          val _tmpPreferredOccasions: String
          _tmpPreferredOccasions = _stmt.getText(_columnIndexOfPreferredOccasions)
          val _tmpClothingPreferences: String
          _tmpClothingPreferences = _stmt.getText(_columnIndexOfClothingPreferences)
          val _tmpHeightMeasurement: String
          _tmpHeightMeasurement = _stmt.getText(_columnIndexOfHeightMeasurement)
          val _tmpChestMeasurement: String
          _tmpChestMeasurement = _stmt.getText(_columnIndexOfChestMeasurement)
          val _tmpWaistMeasurement: String
          _tmpWaistMeasurement = _stmt.getText(_columnIndexOfWaistMeasurement)
          val _tmpHipsMeasurement: String
          _tmpHipsMeasurement = _stmt.getText(_columnIndexOfHipsMeasurement)
          val _tmpInseamMeasurement: String
          _tmpInseamMeasurement = _stmt.getText(_columnIndexOfInseamMeasurement)
          val _tmpMonthlyShoppingBudget: Double
          _tmpMonthlyShoppingBudget = _stmt.getDouble(_columnIndexOfMonthlyShoppingBudget)
          _result =
              UserProfile(_tmpId,_tmpDisplayName,_tmpStylePersona,_tmpTopSize,_tmpBottomSize,_tmpOuterwearSize,_tmpDressSize,_tmpShoeSize,_tmpFavoriteColors,_tmpPreferredStyles,_tmpFavoriteBrands,_tmpPreferredOccasions,_tmpClothingPreferences,_tmpHeightMeasurement,_tmpChestMeasurement,_tmpWaistMeasurement,_tmpHipsMeasurement,_tmpInseamMeasurement,_tmpMonthlyShoppingBudget)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllReminders(): Flow<List<Reminder>> {
    val _sql: String = "SELECT * FROM reminders ORDER BY targetDateIso ASC, targetTime ASC"
    return createFlow(__db, false, arrayOf("reminders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfReminderType: Int = getColumnIndexOrThrow(_stmt, "reminderType")
        val _columnIndexOfTargetDateIso: Int = getColumnIndexOrThrow(_stmt, "targetDateIso")
        val _columnIndexOfTargetTime: Int = getColumnIndexOrThrow(_stmt, "targetTime")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "isEnabled")
        val _columnIndexOfRelatedEntityId: Int = getColumnIndexOrThrow(_stmt, "relatedEntityId")
        val _result: MutableList<Reminder> = mutableListOf()
        while (_stmt.step()) {
          val _item: Reminder
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpReminderType: String
          _tmpReminderType = _stmt.getText(_columnIndexOfReminderType)
          val _tmpTargetDateIso: String
          _tmpTargetDateIso = _stmt.getText(_columnIndexOfTargetDateIso)
          val _tmpTargetTime: String
          _tmpTargetTime = _stmt.getText(_columnIndexOfTargetTime)
          val _tmpIsEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp != 0
          val _tmpRelatedEntityId: Long?
          if (_stmt.isNull(_columnIndexOfRelatedEntityId)) {
            _tmpRelatedEntityId = null
          } else {
            _tmpRelatedEntityId = _stmt.getLong(_columnIndexOfRelatedEntityId)
          }
          _item =
              Reminder(_tmpId,_tmpTitle,_tmpMessage,_tmpReminderType,_tmpTargetDateIso,_tmpTargetTime,_tmpIsEnabled,_tmpRelatedEntityId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRemindersOnce(): List<Reminder> {
    val _sql: String = "SELECT * FROM reminders ORDER BY targetDateIso ASC, targetTime ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfReminderType: Int = getColumnIndexOrThrow(_stmt, "reminderType")
        val _columnIndexOfTargetDateIso: Int = getColumnIndexOrThrow(_stmt, "targetDateIso")
        val _columnIndexOfTargetTime: Int = getColumnIndexOrThrow(_stmt, "targetTime")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "isEnabled")
        val _columnIndexOfRelatedEntityId: Int = getColumnIndexOrThrow(_stmt, "relatedEntityId")
        val _result: MutableList<Reminder> = mutableListOf()
        while (_stmt.step()) {
          val _item: Reminder
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpReminderType: String
          _tmpReminderType = _stmt.getText(_columnIndexOfReminderType)
          val _tmpTargetDateIso: String
          _tmpTargetDateIso = _stmt.getText(_columnIndexOfTargetDateIso)
          val _tmpTargetTime: String
          _tmpTargetTime = _stmt.getText(_columnIndexOfTargetTime)
          val _tmpIsEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp != 0
          val _tmpRelatedEntityId: Long?
          if (_stmt.isNull(_columnIndexOfRelatedEntityId)) {
            _tmpRelatedEntityId = null
          } else {
            _tmpRelatedEntityId = _stmt.getLong(_columnIndexOfRelatedEntityId)
          }
          _item =
              Reminder(_tmpId,_tmpTitle,_tmpMessage,_tmpReminderType,_tmpTargetDateIso,_tmpTargetTime,_tmpIsEnabled,_tmpRelatedEntityId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAppPreferences(): Flow<AppPreferences?> {
    val _sql: String = "SELECT * FROM app_preferences WHERE id = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("app_preferences")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfThemeMode: Int = getColumnIndexOrThrow(_stmt, "themeMode")
        val _columnIndexOfAccentPalette: Int = getColumnIndexOrThrow(_stmt, "accentPalette")
        val _columnIndexOfCurrencySymbol: Int = getColumnIndexOrThrow(_stmt, "currencySymbol")
        val _columnIndexOfCurrencyCode: Int = getColumnIndexOrThrow(_stmt, "currencyCode")
        val _columnIndexOfMeasurementUnit: Int = getColumnIndexOrThrow(_stmt, "measurementUnit")
        val _columnIndexOfLanguageLabel: Int = getColumnIndexOrThrow(_stmt, "languageLabel")
        val _columnIndexOfNotifyTomorrowOutfit: Int = getColumnIndexOrThrow(_stmt,
            "notifyTomorrowOutfit")
        val _columnIndexOfNotifyUpcomingEvents: Int = getColumnIndexOrThrow(_stmt,
            "notifyUpcomingEvents")
        val _columnIndexOfNotifyPacking: Int = getColumnIndexOrThrow(_stmt, "notifyPacking")
        val _columnIndexOfNotifyWishlist: Int = getColumnIndexOrThrow(_stmt, "notifyWishlist")
        val _columnIndexOfNotifyWardrobeOrganization: Int = getColumnIndexOrThrow(_stmt,
            "notifyWardrobeOrganization")
        val _columnIndexOfAppLockEnabled: Int = getColumnIndexOrThrow(_stmt, "appLockEnabled")
        val _columnIndexOfAppLockPin: Int = getColumnIndexOrThrow(_stmt, "appLockPin")
        val _columnIndexOfPrivateMeasurementsHidden: Int = getColumnIndexOrThrow(_stmt,
            "privateMeasurementsHidden")
        val _columnIndexOfIsWearlyProSubscribed: Int = getColumnIndexOrThrow(_stmt,
            "isWearlyProSubscribed")
        val _columnIndexOfActivePlanId: Int = getColumnIndexOrThrow(_stmt, "activePlanId")
        val _result: AppPreferences?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpThemeMode: String
          _tmpThemeMode = _stmt.getText(_columnIndexOfThemeMode)
          val _tmpAccentPalette: String
          _tmpAccentPalette = _stmt.getText(_columnIndexOfAccentPalette)
          val _tmpCurrencySymbol: String
          _tmpCurrencySymbol = _stmt.getText(_columnIndexOfCurrencySymbol)
          val _tmpCurrencyCode: String
          _tmpCurrencyCode = _stmt.getText(_columnIndexOfCurrencyCode)
          val _tmpMeasurementUnit: String
          _tmpMeasurementUnit = _stmt.getText(_columnIndexOfMeasurementUnit)
          val _tmpLanguageLabel: String
          _tmpLanguageLabel = _stmt.getText(_columnIndexOfLanguageLabel)
          val _tmpNotifyTomorrowOutfit: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfNotifyTomorrowOutfit).toInt()
          _tmpNotifyTomorrowOutfit = _tmp != 0
          val _tmpNotifyUpcomingEvents: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotifyUpcomingEvents).toInt()
          _tmpNotifyUpcomingEvents = _tmp_1 != 0
          val _tmpNotifyPacking: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfNotifyPacking).toInt()
          _tmpNotifyPacking = _tmp_2 != 0
          val _tmpNotifyWishlist: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfNotifyWishlist).toInt()
          _tmpNotifyWishlist = _tmp_3 != 0
          val _tmpNotifyWardrobeOrganization: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfNotifyWardrobeOrganization).toInt()
          _tmpNotifyWardrobeOrganization = _tmp_4 != 0
          val _tmpAppLockEnabled: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfAppLockEnabled).toInt()
          _tmpAppLockEnabled = _tmp_5 != 0
          val _tmpAppLockPin: String
          _tmpAppLockPin = _stmt.getText(_columnIndexOfAppLockPin)
          val _tmpPrivateMeasurementsHidden: Boolean
          val _tmp_6: Int
          _tmp_6 = _stmt.getLong(_columnIndexOfPrivateMeasurementsHidden).toInt()
          _tmpPrivateMeasurementsHidden = _tmp_6 != 0
          val _tmpIsWearlyProSubscribed: Boolean
          val _tmp_7: Int
          _tmp_7 = _stmt.getLong(_columnIndexOfIsWearlyProSubscribed).toInt()
          _tmpIsWearlyProSubscribed = _tmp_7 != 0
          val _tmpActivePlanId: String
          _tmpActivePlanId = _stmt.getText(_columnIndexOfActivePlanId)
          _result =
              AppPreferences(_tmpId,_tmpThemeMode,_tmpAccentPalette,_tmpCurrencySymbol,_tmpCurrencyCode,_tmpMeasurementUnit,_tmpLanguageLabel,_tmpNotifyTomorrowOutfit,_tmpNotifyUpcomingEvents,_tmpNotifyPacking,_tmpNotifyWishlist,_tmpNotifyWardrobeOrganization,_tmpAppLockEnabled,_tmpAppLockPin,_tmpPrivateMeasurementsHidden,_tmpIsWearlyProSubscribed,_tmpActivePlanId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAppPreferencesOnce(): AppPreferences? {
    val _sql: String = "SELECT * FROM app_preferences WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfThemeMode: Int = getColumnIndexOrThrow(_stmt, "themeMode")
        val _columnIndexOfAccentPalette: Int = getColumnIndexOrThrow(_stmt, "accentPalette")
        val _columnIndexOfCurrencySymbol: Int = getColumnIndexOrThrow(_stmt, "currencySymbol")
        val _columnIndexOfCurrencyCode: Int = getColumnIndexOrThrow(_stmt, "currencyCode")
        val _columnIndexOfMeasurementUnit: Int = getColumnIndexOrThrow(_stmt, "measurementUnit")
        val _columnIndexOfLanguageLabel: Int = getColumnIndexOrThrow(_stmt, "languageLabel")
        val _columnIndexOfNotifyTomorrowOutfit: Int = getColumnIndexOrThrow(_stmt,
            "notifyTomorrowOutfit")
        val _columnIndexOfNotifyUpcomingEvents: Int = getColumnIndexOrThrow(_stmt,
            "notifyUpcomingEvents")
        val _columnIndexOfNotifyPacking: Int = getColumnIndexOrThrow(_stmt, "notifyPacking")
        val _columnIndexOfNotifyWishlist: Int = getColumnIndexOrThrow(_stmt, "notifyWishlist")
        val _columnIndexOfNotifyWardrobeOrganization: Int = getColumnIndexOrThrow(_stmt,
            "notifyWardrobeOrganization")
        val _columnIndexOfAppLockEnabled: Int = getColumnIndexOrThrow(_stmt, "appLockEnabled")
        val _columnIndexOfAppLockPin: Int = getColumnIndexOrThrow(_stmt, "appLockPin")
        val _columnIndexOfPrivateMeasurementsHidden: Int = getColumnIndexOrThrow(_stmt,
            "privateMeasurementsHidden")
        val _columnIndexOfIsWearlyProSubscribed: Int = getColumnIndexOrThrow(_stmt,
            "isWearlyProSubscribed")
        val _columnIndexOfActivePlanId: Int = getColumnIndexOrThrow(_stmt, "activePlanId")
        val _result: AppPreferences?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpThemeMode: String
          _tmpThemeMode = _stmt.getText(_columnIndexOfThemeMode)
          val _tmpAccentPalette: String
          _tmpAccentPalette = _stmt.getText(_columnIndexOfAccentPalette)
          val _tmpCurrencySymbol: String
          _tmpCurrencySymbol = _stmt.getText(_columnIndexOfCurrencySymbol)
          val _tmpCurrencyCode: String
          _tmpCurrencyCode = _stmt.getText(_columnIndexOfCurrencyCode)
          val _tmpMeasurementUnit: String
          _tmpMeasurementUnit = _stmt.getText(_columnIndexOfMeasurementUnit)
          val _tmpLanguageLabel: String
          _tmpLanguageLabel = _stmt.getText(_columnIndexOfLanguageLabel)
          val _tmpNotifyTomorrowOutfit: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfNotifyTomorrowOutfit).toInt()
          _tmpNotifyTomorrowOutfit = _tmp != 0
          val _tmpNotifyUpcomingEvents: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotifyUpcomingEvents).toInt()
          _tmpNotifyUpcomingEvents = _tmp_1 != 0
          val _tmpNotifyPacking: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfNotifyPacking).toInt()
          _tmpNotifyPacking = _tmp_2 != 0
          val _tmpNotifyWishlist: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfNotifyWishlist).toInt()
          _tmpNotifyWishlist = _tmp_3 != 0
          val _tmpNotifyWardrobeOrganization: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfNotifyWardrobeOrganization).toInt()
          _tmpNotifyWardrobeOrganization = _tmp_4 != 0
          val _tmpAppLockEnabled: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfAppLockEnabled).toInt()
          _tmpAppLockEnabled = _tmp_5 != 0
          val _tmpAppLockPin: String
          _tmpAppLockPin = _stmt.getText(_columnIndexOfAppLockPin)
          val _tmpPrivateMeasurementsHidden: Boolean
          val _tmp_6: Int
          _tmp_6 = _stmt.getLong(_columnIndexOfPrivateMeasurementsHidden).toInt()
          _tmpPrivateMeasurementsHidden = _tmp_6 != 0
          val _tmpIsWearlyProSubscribed: Boolean
          val _tmp_7: Int
          _tmp_7 = _stmt.getLong(_columnIndexOfIsWearlyProSubscribed).toInt()
          _tmpIsWearlyProSubscribed = _tmp_7 != 0
          val _tmpActivePlanId: String
          _tmpActivePlanId = _stmt.getText(_columnIndexOfActivePlanId)
          _result =
              AppPreferences(_tmpId,_tmpThemeMode,_tmpAccentPalette,_tmpCurrencySymbol,_tmpCurrencyCode,_tmpMeasurementUnit,_tmpLanguageLabel,_tmpNotifyTomorrowOutfit,_tmpNotifyUpcomingEvents,_tmpNotifyPacking,_tmpNotifyWishlist,_tmpNotifyWardrobeOrganization,_tmpAppLockEnabled,_tmpAppLockPin,_tmpPrivateMeasurementsHidden,_tmpIsWearlyProSubscribed,_tmpActivePlanId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteClothingItemById(id: Long) {
    val _sql: String = "DELETE FROM clothing_items WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteOutfitById(outfitId: Long) {
    val _sql: String = "DELETE FROM outfits WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, outfitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteOutfitItemsForOutfit(outfitId: Long) {
    val _sql: String = "DELETE FROM outfit_items WHERE outfitId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, outfitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteScheduleById(scheduleId: Long) {
    val _sql: String = "DELETE FROM outfit_schedules WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, scheduleId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteWearHistoryById(id: Long) {
    val _sql: String = "DELETE FROM wear_history WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteWishlistItemById(id: Long) {
    val _sql: String = "DELETE FROM wishlist_items WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteCollectionById(collectionId: Long) {
    val _sql: String = "DELETE FROM collections WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, collectionId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeClothingFromCollection(collectionId: Long,
      clothingItemId: Long) {
    val _sql: String = "DELETE FROM collection_items WHERE collectionId = ? AND clothingItemId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, collectionId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, clothingItemId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeOutfitFromCollection(collectionId: Long, outfitId: Long) {
    val _sql: String = "DELETE FROM collection_items WHERE collectionId = ? AND outfitId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, collectionId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, outfitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTripById(tripId: Long) {
    val _sql: String = "DELETE FROM trips WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, tripId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deletePackingItemById(id: Long) {
    val _sql: String = "DELETE FROM packing_items WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteReminderById(id: Long) {
    val _sql: String = "DELETE FROM reminders WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllClothingItems() {
    val _sql: String = "DELETE FROM clothing_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllOutfits() {
    val _sql: String = "DELETE FROM outfits"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllOutfitItems() {
    val _sql: String = "DELETE FROM outfit_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllSchedules() {
    val _sql: String = "DELETE FROM outfit_schedules"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllWearHistory() {
    val _sql: String = "DELETE FROM wear_history"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllWishlistItems() {
    val _sql: String = "DELETE FROM wishlist_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllCollections() {
    val _sql: String = "DELETE FROM collections"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllCollectionItems() {
    val _sql: String = "DELETE FROM collection_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllTrips() {
    val _sql: String = "DELETE FROM trips"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllPackingItems() {
    val _sql: String = "DELETE FROM packing_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllReminders() {
    val _sql: String = "DELETE FROM reminders"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearUserProfile() {
    val _sql: String = "DELETE FROM user_profile"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
