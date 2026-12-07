package com.example.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WearlyDatabase_Impl : WearlyDatabase() {
  private val _wearlyDao: Lazy<WearlyDao> = lazy {
    WearlyDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "5afc5b94dab169751c29fa8b3974113c", "1363ab169d82bb040ff5e8dd509acba1") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `clothing_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `mainPhotoPath` TEXT NOT NULL, `thumbnailPath` TEXT NOT NULL, `additionalPhotosCsv` TEXT NOT NULL, `category` TEXT NOT NULL, `subcategory` TEXT NOT NULL, `brand` TEXT NOT NULL, `size` TEXT NOT NULL, `color` TEXT NOT NULL, `secondaryColors` TEXT NOT NULL, `pattern` TEXT NOT NULL, `material` TEXT NOT NULL, `season` TEXT NOT NULL, `occasion` TEXT NOT NULL, `purchasePrice` REAL NOT NULL, `purchaseDate` TEXT NOT NULL, `purchaseLocation` TEXT NOT NULL, `condition` TEXT NOT NULL, `isFavorite` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL, `notes` TEXT NOT NULL, `dateAdded` INTEGER NOT NULL, `lastWornDate` TEXT, `wearCount` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_category` ON `clothing_items` (`category`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_color` ON `clothing_items` (`color`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_season` ON `clothing_items` (`season`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_occasion` ON `clothing_items` (`occasion`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_isFavorite` ON `clothing_items` (`isFavorite`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_clothing_items_isArchived` ON `clothing_items` (`isArchived`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `outfits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `coverImagePath` TEXT NOT NULL, `isFavorite` INTEGER NOT NULL, `occasion` TEXT NOT NULL, `season` TEXT NOT NULL, `colorCombination` TEXT NOT NULL, `dateCreated` INTEGER NOT NULL, `lastWornDate` TEXT, `wearCount` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfits_occasion` ON `outfits` (`occasion`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfits_season` ON `outfits` (`season`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfits_isFavorite` ON `outfits` (`isFavorite`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `outfit_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `outfitId` INTEGER NOT NULL, `clothingItemId` INTEGER NOT NULL, `slotRole` TEXT NOT NULL, `displayOrder` INTEGER NOT NULL, FOREIGN KEY(`outfitId`) REFERENCES `outfits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`clothingItemId`) REFERENCES `clothing_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfit_items_outfitId` ON `outfit_items` (`outfitId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfit_items_clothingItemId` ON `outfit_items` (`clothingItemId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `outfit_schedules` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateIso` TEXT NOT NULL, `outfitId` INTEGER NOT NULL, `occasionLabel` TEXT NOT NULL, `notes` TEXT NOT NULL, `recurrenceRule` TEXT NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderTime` TEXT NOT NULL, FOREIGN KEY(`outfitId`) REFERENCES `outfits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfit_schedules_dateIso` ON `outfit_schedules` (`dateIso`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_outfit_schedules_outfitId` ON `outfit_schedules` (`outfitId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `wear_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateIso` TEXT NOT NULL, `outfitId` INTEGER, `clothingItemId` INTEGER, `title` TEXT NOT NULL, `occasion` TEXT NOT NULL, `notes` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wear_history_dateIso` ON `wear_history` (`dateIso`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wear_history_outfitId` ON `wear_history` (`outfitId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wear_history_clothingItemId` ON `wear_history` (`clothingItemId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `wishlist_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `brand` TEXT NOT NULL, `category` TEXT NOT NULL, `subcategory` TEXT NOT NULL, `color` TEXT NOT NULL, `estimatedPrice` REAL NOT NULL, `storeName` TEXT NOT NULL, `priority` TEXT NOT NULL, `imagePath` TEXT NOT NULL, `notes` TEXT NOT NULL, `isPurchased` INTEGER NOT NULL, `purchasedPrice` REAL NOT NULL, `purchasedDate` TEXT, `dateAdded` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_items_category` ON `wishlist_items` (`category`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_items_priority` ON `wishlist_items` (`priority`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_items_isPurchased` ON `wishlist_items` (`isPurchased`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `collections` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `seasonTag` TEXT NOT NULL, `dateCreated` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `collection_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `collectionId` INTEGER NOT NULL, `clothingItemId` INTEGER, `outfitId` INTEGER, `dateAdded` INTEGER NOT NULL, FOREIGN KEY(`collectionId`) REFERENCES `collections`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_collection_items_collectionId` ON `collection_items` (`collectionId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_collection_items_clothingItemId` ON `collection_items` (`clothingItemId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_collection_items_outfitId` ON `collection_items` (`outfitId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `trips` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `destination` TEXT NOT NULL, `departureDate` TEXT NOT NULL, `returnDate` TEXT NOT NULL, `tripType` TEXT NOT NULL, `expectedWeather` TEXT NOT NULL, `isTemplate` INTEGER NOT NULL, `notes` TEXT NOT NULL, `dateCreated` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `packing_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `tripId` INTEGER NOT NULL, `clothingItemId` INTEGER, `outfitId` INTEGER, `label` TEXT NOT NULL, `category` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `isPacked` INTEGER NOT NULL, FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_packing_items_tripId` ON `packing_items` (`tripId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_packing_items_isPacked` ON `packing_items` (`isPacked`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER NOT NULL, `displayName` TEXT NOT NULL, `stylePersona` TEXT NOT NULL, `topSize` TEXT NOT NULL, `bottomSize` TEXT NOT NULL, `outerwearSize` TEXT NOT NULL, `dressSize` TEXT NOT NULL, `shoeSize` TEXT NOT NULL, `favoriteColors` TEXT NOT NULL, `preferredStyles` TEXT NOT NULL, `favoriteBrands` TEXT NOT NULL, `preferredOccasions` TEXT NOT NULL, `clothingPreferences` TEXT NOT NULL, `heightMeasurement` TEXT NOT NULL, `chestMeasurement` TEXT NOT NULL, `waistMeasurement` TEXT NOT NULL, `hipsMeasurement` TEXT NOT NULL, `inseamMeasurement` TEXT NOT NULL, `monthlyShoppingBudget` REAL NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `message` TEXT NOT NULL, `reminderType` TEXT NOT NULL, `targetDateIso` TEXT NOT NULL, `targetTime` TEXT NOT NULL, `isEnabled` INTEGER NOT NULL, `relatedEntityId` INTEGER)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `app_preferences` (`id` INTEGER NOT NULL, `themeMode` TEXT NOT NULL, `accentPalette` TEXT NOT NULL, `currencySymbol` TEXT NOT NULL, `currencyCode` TEXT NOT NULL, `measurementUnit` TEXT NOT NULL, `languageLabel` TEXT NOT NULL, `notifyTomorrowOutfit` INTEGER NOT NULL, `notifyUpcomingEvents` INTEGER NOT NULL, `notifyPacking` INTEGER NOT NULL, `notifyWishlist` INTEGER NOT NULL, `notifyWardrobeOrganization` INTEGER NOT NULL, `appLockEnabled` INTEGER NOT NULL, `appLockPin` TEXT NOT NULL, `privateMeasurementsHidden` INTEGER NOT NULL, `isWearlyProSubscribed` INTEGER NOT NULL, `activePlanId` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5afc5b94dab169751c29fa8b3974113c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `clothing_items`")
        connection.execSQL("DROP TABLE IF EXISTS `outfits`")
        connection.execSQL("DROP TABLE IF EXISTS `outfit_items`")
        connection.execSQL("DROP TABLE IF EXISTS `outfit_schedules`")
        connection.execSQL("DROP TABLE IF EXISTS `wear_history`")
        connection.execSQL("DROP TABLE IF EXISTS `wishlist_items`")
        connection.execSQL("DROP TABLE IF EXISTS `collections`")
        connection.execSQL("DROP TABLE IF EXISTS `collection_items`")
        connection.execSQL("DROP TABLE IF EXISTS `trips`")
        connection.execSQL("DROP TABLE IF EXISTS `packing_items`")
        connection.execSQL("DROP TABLE IF EXISTS `user_profile`")
        connection.execSQL("DROP TABLE IF EXISTS `reminders`")
        connection.execSQL("DROP TABLE IF EXISTS `app_preferences`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsClothingItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsClothingItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("mainPhotoPath", TableInfo.Column("mainPhotoPath", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("thumbnailPath", TableInfo.Column("thumbnailPath", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("additionalPhotosCsv", TableInfo.Column("additionalPhotosCsv",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("subcategory", TableInfo.Column("subcategory", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("brand", TableInfo.Column("brand", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("size", TableInfo.Column("size", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("color", TableInfo.Column("color", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("secondaryColors", TableInfo.Column("secondaryColors", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("pattern", TableInfo.Column("pattern", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("material", TableInfo.Column("material", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("season", TableInfo.Column("season", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("occasion", TableInfo.Column("occasion", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("purchasePrice", TableInfo.Column("purchasePrice", "REAL", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("purchaseDate", TableInfo.Column("purchaseDate", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("purchaseLocation", TableInfo.Column("purchaseLocation", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("condition", TableInfo.Column("condition", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("isFavorite", TableInfo.Column("isFavorite", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("isArchived", TableInfo.Column("isArchived", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("dateAdded", TableInfo.Column("dateAdded", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("lastWornDate", TableInfo.Column("lastWornDate", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsClothingItems.put("wearCount", TableInfo.Column("wearCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysClothingItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesClothingItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_category", false,
            listOf("category"), listOf("ASC")))
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_color", false,
            listOf("color"), listOf("ASC")))
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_season", false,
            listOf("season"), listOf("ASC")))
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_occasion", false,
            listOf("occasion"), listOf("ASC")))
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_isFavorite", false,
            listOf("isFavorite"), listOf("ASC")))
        _indicesClothingItems.add(TableInfo.Index("index_clothing_items_isArchived", false,
            listOf("isArchived"), listOf("ASC")))
        val _infoClothingItems: TableInfo = TableInfo("clothing_items", _columnsClothingItems,
            _foreignKeysClothingItems, _indicesClothingItems)
        val _existingClothingItems: TableInfo = read(connection, "clothing_items")
        if (!_infoClothingItems.equals(_existingClothingItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |clothing_items(com.example.data.local.ClothingItem).
              | Expected:
              |""".trimMargin() + _infoClothingItems + """
              |
              | Found:
              |""".trimMargin() + _existingClothingItems)
        }
        val _columnsOutfits: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOutfits.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("description", TableInfo.Column("description", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("coverImagePath", TableInfo.Column("coverImagePath", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("isFavorite", TableInfo.Column("isFavorite", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("occasion", TableInfo.Column("occasion", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("season", TableInfo.Column("season", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("colorCombination", TableInfo.Column("colorCombination", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("dateCreated", TableInfo.Column("dateCreated", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("lastWornDate", TableInfo.Column("lastWornDate", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfits.put("wearCount", TableInfo.Column("wearCount", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOutfits: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOutfits: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOutfits.add(TableInfo.Index("index_outfits_occasion", false, listOf("occasion"),
            listOf("ASC")))
        _indicesOutfits.add(TableInfo.Index("index_outfits_season", false, listOf("season"),
            listOf("ASC")))
        _indicesOutfits.add(TableInfo.Index("index_outfits_isFavorite", false, listOf("isFavorite"),
            listOf("ASC")))
        val _infoOutfits: TableInfo = TableInfo("outfits", _columnsOutfits, _foreignKeysOutfits,
            _indicesOutfits)
        val _existingOutfits: TableInfo = read(connection, "outfits")
        if (!_infoOutfits.equals(_existingOutfits)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |outfits(com.example.data.local.Outfit).
              | Expected:
              |""".trimMargin() + _infoOutfits + """
              |
              | Found:
              |""".trimMargin() + _existingOutfits)
        }
        val _columnsOutfitItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOutfitItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitItems.put("outfitId", TableInfo.Column("outfitId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitItems.put("clothingItemId", TableInfo.Column("clothingItemId", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitItems.put("slotRole", TableInfo.Column("slotRole", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitItems.put("displayOrder", TableInfo.Column("displayOrder", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOutfitItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysOutfitItems.add(TableInfo.ForeignKey("outfits", "CASCADE", "NO ACTION",
            listOf("outfitId"), listOf("id")))
        _foreignKeysOutfitItems.add(TableInfo.ForeignKey("clothing_items", "CASCADE", "NO ACTION",
            listOf("clothingItemId"), listOf("id")))
        val _indicesOutfitItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOutfitItems.add(TableInfo.Index("index_outfit_items_outfitId", false,
            listOf("outfitId"), listOf("ASC")))
        _indicesOutfitItems.add(TableInfo.Index("index_outfit_items_clothingItemId", false,
            listOf("clothingItemId"), listOf("ASC")))
        val _infoOutfitItems: TableInfo = TableInfo("outfit_items", _columnsOutfitItems,
            _foreignKeysOutfitItems, _indicesOutfitItems)
        val _existingOutfitItems: TableInfo = read(connection, "outfit_items")
        if (!_infoOutfitItems.equals(_existingOutfitItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |outfit_items(com.example.data.local.OutfitItem).
              | Expected:
              |""".trimMargin() + _infoOutfitItems + """
              |
              | Found:
              |""".trimMargin() + _existingOutfitItems)
        }
        val _columnsOutfitSchedules: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOutfitSchedules.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("dateIso", TableInfo.Column("dateIso", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("outfitId", TableInfo.Column("outfitId", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("occasionLabel", TableInfo.Column("occasionLabel", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("recurrenceRule", TableInfo.Column("recurrenceRule", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("reminderEnabled", TableInfo.Column("reminderEnabled",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOutfitSchedules.put("reminderTime", TableInfo.Column("reminderTime", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOutfitSchedules: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysOutfitSchedules.add(TableInfo.ForeignKey("outfits", "CASCADE", "NO ACTION",
            listOf("outfitId"), listOf("id")))
        val _indicesOutfitSchedules: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOutfitSchedules.add(TableInfo.Index("index_outfit_schedules_dateIso", false,
            listOf("dateIso"), listOf("ASC")))
        _indicesOutfitSchedules.add(TableInfo.Index("index_outfit_schedules_outfitId", false,
            listOf("outfitId"), listOf("ASC")))
        val _infoOutfitSchedules: TableInfo = TableInfo("outfit_schedules", _columnsOutfitSchedules,
            _foreignKeysOutfitSchedules, _indicesOutfitSchedules)
        val _existingOutfitSchedules: TableInfo = read(connection, "outfit_schedules")
        if (!_infoOutfitSchedules.equals(_existingOutfitSchedules)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |outfit_schedules(com.example.data.local.OutfitSchedule).
              | Expected:
              |""".trimMargin() + _infoOutfitSchedules + """
              |
              | Found:
              |""".trimMargin() + _existingOutfitSchedules)
        }
        val _columnsWearHistory: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWearHistory.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("dateIso", TableInfo.Column("dateIso", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("outfitId", TableInfo.Column("outfitId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("clothingItemId", TableInfo.Column("clothingItemId", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("occasion", TableInfo.Column("occasion", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWearHistory.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWearHistory: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWearHistory: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesWearHistory.add(TableInfo.Index("index_wear_history_dateIso", false,
            listOf("dateIso"), listOf("ASC")))
        _indicesWearHistory.add(TableInfo.Index("index_wear_history_outfitId", false,
            listOf("outfitId"), listOf("ASC")))
        _indicesWearHistory.add(TableInfo.Index("index_wear_history_clothingItemId", false,
            listOf("clothingItemId"), listOf("ASC")))
        val _infoWearHistory: TableInfo = TableInfo("wear_history", _columnsWearHistory,
            _foreignKeysWearHistory, _indicesWearHistory)
        val _existingWearHistory: TableInfo = read(connection, "wear_history")
        if (!_infoWearHistory.equals(_existingWearHistory)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |wear_history(com.example.data.local.WearHistory).
              | Expected:
              |""".trimMargin() + _infoWearHistory + """
              |
              | Found:
              |""".trimMargin() + _existingWearHistory)
        }
        val _columnsWishlistItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWishlistItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("brand", TableInfo.Column("brand", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("subcategory", TableInfo.Column("subcategory", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("color", TableInfo.Column("color", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("estimatedPrice", TableInfo.Column("estimatedPrice", "REAL", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("storeName", TableInfo.Column("storeName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("priority", TableInfo.Column("priority", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("imagePath", TableInfo.Column("imagePath", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("isPurchased", TableInfo.Column("isPurchased", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("purchasedPrice", TableInfo.Column("purchasedPrice", "REAL", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("purchasedDate", TableInfo.Column("purchasedDate", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWishlistItems.put("dateAdded", TableInfo.Column("dateAdded", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWishlistItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWishlistItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesWishlistItems.add(TableInfo.Index("index_wishlist_items_category", false,
            listOf("category"), listOf("ASC")))
        _indicesWishlistItems.add(TableInfo.Index("index_wishlist_items_priority", false,
            listOf("priority"), listOf("ASC")))
        _indicesWishlistItems.add(TableInfo.Index("index_wishlist_items_isPurchased", false,
            listOf("isPurchased"), listOf("ASC")))
        val _infoWishlistItems: TableInfo = TableInfo("wishlist_items", _columnsWishlistItems,
            _foreignKeysWishlistItems, _indicesWishlistItems)
        val _existingWishlistItems: TableInfo = read(connection, "wishlist_items")
        if (!_infoWishlistItems.equals(_existingWishlistItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |wishlist_items(com.example.data.local.WishlistItem).
              | Expected:
              |""".trimMargin() + _infoWishlistItems + """
              |
              | Found:
              |""".trimMargin() + _existingWishlistItems)
        }
        val _columnsCollections: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCollections.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCollections.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCollections.put("description", TableInfo.Column("description", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCollections.put("seasonTag", TableInfo.Column("seasonTag", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCollections.put("dateCreated", TableInfo.Column("dateCreated", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCollections: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCollections: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCollections: TableInfo = TableInfo("collections", _columnsCollections,
            _foreignKeysCollections, _indicesCollections)
        val _existingCollections: TableInfo = read(connection, "collections")
        if (!_infoCollections.equals(_existingCollections)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |collections(com.example.data.local.Collection).
              | Expected:
              |""".trimMargin() + _infoCollections + """
              |
              | Found:
              |""".trimMargin() + _existingCollections)
        }
        val _columnsCollectionItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCollectionItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCollectionItems.put("collectionId", TableInfo.Column("collectionId", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCollectionItems.put("clothingItemId", TableInfo.Column("clothingItemId", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCollectionItems.put("outfitId", TableInfo.Column("outfitId", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCollectionItems.put("dateAdded", TableInfo.Column("dateAdded", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCollectionItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysCollectionItems.add(TableInfo.ForeignKey("collections", "CASCADE", "NO ACTION",
            listOf("collectionId"), listOf("id")))
        val _indicesCollectionItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCollectionItems.add(TableInfo.Index("index_collection_items_collectionId", false,
            listOf("collectionId"), listOf("ASC")))
        _indicesCollectionItems.add(TableInfo.Index("index_collection_items_clothingItemId", false,
            listOf("clothingItemId"), listOf("ASC")))
        _indicesCollectionItems.add(TableInfo.Index("index_collection_items_outfitId", false,
            listOf("outfitId"), listOf("ASC")))
        val _infoCollectionItems: TableInfo = TableInfo("collection_items", _columnsCollectionItems,
            _foreignKeysCollectionItems, _indicesCollectionItems)
        val _existingCollectionItems: TableInfo = read(connection, "collection_items")
        if (!_infoCollectionItems.equals(_existingCollectionItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |collection_items(com.example.data.local.CollectionItem).
              | Expected:
              |""".trimMargin() + _infoCollectionItems + """
              |
              | Found:
              |""".trimMargin() + _existingCollectionItems)
        }
        val _columnsTrips: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTrips.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("destination", TableInfo.Column("destination", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("departureDate", TableInfo.Column("departureDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("returnDate", TableInfo.Column("returnDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("tripType", TableInfo.Column("tripType", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("expectedWeather", TableInfo.Column("expectedWeather", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("isTemplate", TableInfo.Column("isTemplate", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("dateCreated", TableInfo.Column("dateCreated", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTrips: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTrips: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTrips: TableInfo = TableInfo("trips", _columnsTrips, _foreignKeysTrips,
            _indicesTrips)
        val _existingTrips: TableInfo = read(connection, "trips")
        if (!_infoTrips.equals(_existingTrips)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |trips(com.example.data.local.Trip).
              | Expected:
              |""".trimMargin() + _infoTrips + """
              |
              | Found:
              |""".trimMargin() + _existingTrips)
        }
        val _columnsPackingItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPackingItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("tripId", TableInfo.Column("tripId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("clothingItemId", TableInfo.Column("clothingItemId", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("outfitId", TableInfo.Column("outfitId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("label", TableInfo.Column("label", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("quantity", TableInfo.Column("quantity", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPackingItems.put("isPacked", TableInfo.Column("isPacked", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPackingItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysPackingItems.add(TableInfo.ForeignKey("trips", "CASCADE", "NO ACTION",
            listOf("tripId"), listOf("id")))
        val _indicesPackingItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPackingItems.add(TableInfo.Index("index_packing_items_tripId", false,
            listOf("tripId"), listOf("ASC")))
        _indicesPackingItems.add(TableInfo.Index("index_packing_items_isPacked", false,
            listOf("isPacked"), listOf("ASC")))
        val _infoPackingItems: TableInfo = TableInfo("packing_items", _columnsPackingItems,
            _foreignKeysPackingItems, _indicesPackingItems)
        val _existingPackingItems: TableInfo = read(connection, "packing_items")
        if (!_infoPackingItems.equals(_existingPackingItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |packing_items(com.example.data.local.PackingItem).
              | Expected:
              |""".trimMargin() + _infoPackingItems + """
              |
              | Found:
              |""".trimMargin() + _existingPackingItems)
        }
        val _columnsUserProfile: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUserProfile.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("displayName", TableInfo.Column("displayName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("stylePersona", TableInfo.Column("stylePersona", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("topSize", TableInfo.Column("topSize", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("bottomSize", TableInfo.Column("bottomSize", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("outerwearSize", TableInfo.Column("outerwearSize", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("dressSize", TableInfo.Column("dressSize", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("shoeSize", TableInfo.Column("shoeSize", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("favoriteColors", TableInfo.Column("favoriteColors", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("preferredStyles", TableInfo.Column("preferredStyles", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("favoriteBrands", TableInfo.Column("favoriteBrands", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("preferredOccasions", TableInfo.Column("preferredOccasions", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("clothingPreferences", TableInfo.Column("clothingPreferences",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("heightMeasurement", TableInfo.Column("heightMeasurement", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("chestMeasurement", TableInfo.Column("chestMeasurement", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("waistMeasurement", TableInfo.Column("waistMeasurement", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("hipsMeasurement", TableInfo.Column("hipsMeasurement", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("inseamMeasurement", TableInfo.Column("inseamMeasurement", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("monthlyShoppingBudget", TableInfo.Column("monthlyShoppingBudget",
            "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUserProfile: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUserProfile: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUserProfile: TableInfo = TableInfo("user_profile", _columnsUserProfile,
            _foreignKeysUserProfile, _indicesUserProfile)
        val _existingUserProfile: TableInfo = read(connection, "user_profile")
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |user_profile(com.example.data.local.UserProfile).
              | Expected:
              |""".trimMargin() + _infoUserProfile + """
              |
              | Found:
              |""".trimMargin() + _existingUserProfile)
        }
        val _columnsReminders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReminders.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("message", TableInfo.Column("message", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("reminderType", TableInfo.Column("reminderType", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("targetDateIso", TableInfo.Column("targetDateIso", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("targetTime", TableInfo.Column("targetTime", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("isEnabled", TableInfo.Column("isEnabled", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("relatedEntityId", TableInfo.Column("relatedEntityId", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReminders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReminders: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoReminders: TableInfo = TableInfo("reminders", _columnsReminders,
            _foreignKeysReminders, _indicesReminders)
        val _existingReminders: TableInfo = read(connection, "reminders")
        if (!_infoReminders.equals(_existingReminders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |reminders(com.example.data.local.Reminder).
              | Expected:
              |""".trimMargin() + _infoReminders + """
              |
              | Found:
              |""".trimMargin() + _existingReminders)
        }
        val _columnsAppPreferences: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAppPreferences.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("themeMode", TableInfo.Column("themeMode", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("accentPalette", TableInfo.Column("accentPalette", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("currencySymbol", TableInfo.Column("currencySymbol", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("currencyCode", TableInfo.Column("currencyCode", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("measurementUnit", TableInfo.Column("measurementUnit", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("languageLabel", TableInfo.Column("languageLabel", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("notifyTomorrowOutfit", TableInfo.Column("notifyTomorrowOutfit",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("notifyUpcomingEvents", TableInfo.Column("notifyUpcomingEvents",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("notifyPacking", TableInfo.Column("notifyPacking", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("notifyWishlist", TableInfo.Column("notifyWishlist", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("notifyWardrobeOrganization",
            TableInfo.Column("notifyWardrobeOrganization", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("appLockEnabled", TableInfo.Column("appLockEnabled", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("appLockPin", TableInfo.Column("appLockPin", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("privateMeasurementsHidden",
            TableInfo.Column("privateMeasurementsHidden", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("isWearlyProSubscribed",
            TableInfo.Column("isWearlyProSubscribed", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAppPreferences.put("activePlanId", TableInfo.Column("activePlanId", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAppPreferences: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAppPreferences: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAppPreferences: TableInfo = TableInfo("app_preferences", _columnsAppPreferences,
            _foreignKeysAppPreferences, _indicesAppPreferences)
        val _existingAppPreferences: TableInfo = read(connection, "app_preferences")
        if (!_infoAppPreferences.equals(_existingAppPreferences)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |app_preferences(com.example.data.local.AppPreferences).
              | Expected:
              |""".trimMargin() + _infoAppPreferences + """
              |
              | Found:
              |""".trimMargin() + _existingAppPreferences)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "clothing_items", "outfits",
        "outfit_items", "outfit_schedules", "wear_history", "wishlist_items", "collections",
        "collection_items", "trips", "packing_items", "user_profile", "reminders",
        "app_preferences")
  }

  public override fun clearAllTables() {
    super.performClear(true, "clothing_items", "outfits", "outfit_items", "outfit_schedules",
        "wear_history", "wishlist_items", "collections", "collection_items", "trips",
        "packing_items", "user_profile", "reminders", "app_preferences")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(WearlyDao::class, WearlyDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun wearlyDao(): WearlyDao = _wearlyDao.value
}
