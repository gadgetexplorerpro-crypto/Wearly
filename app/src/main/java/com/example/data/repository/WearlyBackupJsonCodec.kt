package com.example.data.repository

import com.example.data.local.*
import com.example.data.local.Collection
import org.json.JSONArray
import org.json.JSONObject

/**
 * Zero-dependency offline JSON codec for Wearly backup export & restore
 * using Android's built-in org.json APIs.
 */
internal object WearlyBackupJsonCodec {

    fun encode(payload: WearlyBackupPayload): String {
        val root = JSONObject()
        root.put("exportedAtMillis", payload.exportedAtMillis)
        root.put("appVersion", payload.appVersion)
        root.put("clothingItems", JSONArray().apply {
            payload.clothingItems.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("mainPhotoPath", c.mainPhotoPath)
                    put("thumbnailPath", c.thumbnailPath)
                    put("additionalPhotosCsv", c.additionalPhotosCsv)
                    put("category", c.category)
                    put("subcategory", c.subcategory)
                    put("brand", c.brand)
                    put("size", c.size)
                    put("color", c.color)
                    put("secondaryColors", c.secondaryColors)
                    put("pattern", c.pattern)
                    put("material", c.material)
                    put("season", c.season)
                    put("occasion", c.occasion)
                    put("purchasePrice", c.purchasePrice)
                    put("purchaseDate", c.purchaseDate)
                    put("purchaseLocation", c.purchaseLocation)
                    put("condition", c.condition)
                    put("isFavorite", c.isFavorite)
                    put("isArchived", c.isArchived)
                    put("notes", c.notes)
                    put("dateAdded", c.dateAdded)
                    put("lastWornDate", c.lastWornDate ?: JSONObject.NULL)
                    put("wearCount", c.wearCount)
                })
            }
        })
        root.put("outfits", JSONArray().apply {
            payload.outfits.forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("title", o.title)
                    put("description", o.description)
                    put("coverImagePath", o.coverImagePath)
                    put("isFavorite", o.isFavorite)
                    put("occasion", o.occasion)
                    put("season", o.season)
                    put("colorCombination", o.colorCombination)
                    put("dateCreated", o.dateCreated)
                    put("lastWornDate", o.lastWornDate ?: JSONObject.NULL)
                    put("wearCount", o.wearCount)
                })
            }
        })
        root.put("outfitItems", JSONArray().apply {
            payload.outfitItems.forEach { oi ->
                put(JSONObject().apply {
                    put("id", oi.id)
                    put("outfitId", oi.outfitId)
                    put("clothingItemId", oi.clothingItemId)
                    put("slotRole", oi.slotRole)
                    put("displayOrder", oi.displayOrder)
                })
            }
        })
        root.put("outfitSchedules", JSONArray().apply {
            payload.outfitSchedules.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("dateIso", s.dateIso)
                    put("outfitId", s.outfitId)
                    put("occasionLabel", s.occasionLabel)
                    put("notes", s.notes)
                    put("recurrenceRule", s.recurrenceRule)
                    put("reminderEnabled", s.reminderEnabled)
                    put("reminderTime", s.reminderTime)
                })
            }
        })
        root.put("wearHistory", JSONArray().apply {
            payload.wearHistory.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("dateIso", w.dateIso)
                    put("outfitId", w.outfitId ?: JSONObject.NULL)
                    put("clothingItemId", w.clothingItemId ?: JSONObject.NULL)
                    put("title", w.title)
                    put("occasion", w.occasion)
                    put("notes", w.notes)
                    put("timestamp", w.timestamp)
                })
            }
        })
        root.put("wishlistItems", JSONArray().apply {
            payload.wishlistItems.forEach { wi ->
                put(JSONObject().apply {
                    put("id", wi.id)
                    put("name", wi.name)
                    put("brand", wi.brand)
                    put("category", wi.category)
                    put("subcategory", wi.subcategory)
                    put("color", wi.color)
                    put("estimatedPrice", wi.estimatedPrice)
                    put("storeName", wi.storeName)
                    put("priority", wi.priority)
                    put("imagePath", wi.imagePath)
                    put("notes", wi.notes)
                    put("isPurchased", wi.isPurchased)
                    put("purchasedPrice", wi.purchasedPrice)
                    put("purchasedDate", wi.purchasedDate ?: JSONObject.NULL)
                    put("dateAdded", wi.dateAdded)
                })
            }
        })
        root.put("collections", JSONArray().apply {
            payload.collections.forEach { col ->
                put(JSONObject().apply {
                    put("id", col.id)
                    put("name", col.name)
                    put("description", col.description)
                    put("seasonTag", col.seasonTag)
                    put("dateCreated", col.dateCreated)
                })
            }
        })
        root.put("collectionItems", JSONArray().apply {
            payload.collectionItems.forEach { ci ->
                put(JSONObject().apply {
                    put("id", ci.id)
                    put("collectionId", ci.collectionId)
                    put("clothingItemId", ci.clothingItemId ?: JSONObject.NULL)
                    put("outfitId", ci.outfitId ?: JSONObject.NULL)
                    put("dateAdded", ci.dateAdded)
                })
            }
        })
        root.put("trips", JSONArray().apply {
            payload.trips.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("destination", t.destination)
                    put("departureDate", t.departureDate)
                    put("returnDate", t.returnDate)
                    put("tripType", t.tripType)
                    put("expectedWeather", t.expectedWeather)
                    put("isTemplate", t.isTemplate)
                    put("notes", t.notes)
                    put("dateCreated", t.dateCreated)
                })
            }
        })
        root.put("packingItems", JSONArray().apply {
            payload.packingItems.forEach { pi ->
                put(JSONObject().apply {
                    put("id", pi.id)
                    put("tripId", pi.tripId)
                    put("clothingItemId", pi.clothingItemId ?: JSONObject.NULL)
                    put("outfitId", pi.outfitId ?: JSONObject.NULL)
                    put("label", pi.label)
                    put("category", pi.category)
                    put("quantity", pi.quantity)
                    put("isPacked", pi.isPacked)
                })
            }
        })
        payload.userProfile?.let { p ->
            root.put("userProfile", JSONObject().apply {
                put("id", p.id)
                put("displayName", p.displayName)
                put("stylePersona", p.stylePersona)
                put("topSize", p.topSize)
                put("bottomSize", p.bottomSize)
                put("outerwearSize", p.outerwearSize)
                put("dressSize", p.dressSize)
                put("shoeSize", p.shoeSize)
                put("favoriteColors", p.favoriteColors)
                put("preferredStyles", p.preferredStyles)
                put("favoriteBrands", p.favoriteBrands)
                put("preferredOccasions", p.preferredOccasions)
                put("clothingPreferences", p.clothingPreferences)
                put("heightMeasurement", p.heightMeasurement)
                put("chestMeasurement", p.chestMeasurement)
                put("waistMeasurement", p.waistMeasurement)
                put("hipsMeasurement", p.hipsMeasurement)
                put("inseamMeasurement", p.inseamMeasurement)
                put("monthlyShoppingBudget", p.monthlyShoppingBudget)
            })
        }
        root.put("reminders", JSONArray().apply {
            payload.reminders.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("message", r.message)
                    put("reminderType", r.reminderType)
                    put("targetDateIso", r.targetDateIso)
                    put("targetTime", r.targetTime)
                    put("isEnabled", r.isEnabled)
                    put("relatedEntityId", r.relatedEntityId ?: JSONObject.NULL)
                })
            }
        })
        payload.appPreferences?.let { pref ->
            root.put("appPreferences", JSONObject().apply {
                put("id", pref.id)
                put("themeMode", pref.themeMode)
                put("accentPalette", pref.accentPalette)
                put("currencySymbol", pref.currencySymbol)
                put("currencyCode", pref.currencyCode)
                put("measurementUnit", pref.measurementUnit)
                put("languageLabel", pref.languageLabel)
                put("notifyTomorrowOutfit", pref.notifyTomorrowOutfit)
                put("notifyUpcomingEvents", pref.notifyUpcomingEvents)
                put("notifyPacking", pref.notifyPacking)
                put("notifyWishlist", pref.notifyWishlist)
                put("notifyWardrobeOrganization", pref.notifyWardrobeOrganization)
                put("appLockEnabled", pref.appLockEnabled)
                put("appLockPin", pref.appLockPin)
                put("privateMeasurementsHidden", pref.privateMeasurementsHidden)
                put("isWearlyProSubscribed", pref.isWearlyProSubscribed)
                put("activePlanId", pref.activePlanId)
            })
        }
        return root.toString(2)
    }

    fun decode(json: String): WearlyBackupPayload {
        val root = JSONObject(json)
        return WearlyBackupPayload(
            exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis()),
            appVersion = root.optString("appVersion", "1.0"),
            clothingItems = root.optJSONArray("clothingItems").mapObjects { o ->
                ClothingItem(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", ""),
                    mainPhotoPath = o.optString("mainPhotoPath", ""),
                    thumbnailPath = o.optString("thumbnailPath", ""),
                    additionalPhotosCsv = o.optString("additionalPhotosCsv", ""),
                    category = o.optString("category", "Tops"),
                    subcategory = o.optString("subcategory", "T-shirts"),
                    brand = o.optString("brand", ""),
                    size = o.optString("size", ""),
                    color = o.optString("color", "Black"),
                    secondaryColors = o.optString("secondaryColors", ""),
                    pattern = o.optString("pattern", "Solid"),
                    material = o.optString("material", "Cotton"),
                    season = o.optString("season", "All Seasons"),
                    occasion = o.optString("occasion", "Casual"),
                    purchasePrice = o.optDouble("purchasePrice", 0.0),
                    purchaseDate = o.optString("purchaseDate", ""),
                    purchaseLocation = o.optString("purchaseLocation", ""),
                    condition = o.optString("condition", "Excellent"),
                    isFavorite = o.optBoolean("isFavorite", false),
                    isArchived = o.optBoolean("isArchived", false),
                    notes = o.optString("notes", ""),
                    dateAdded = o.optLong("dateAdded", System.currentTimeMillis()),
                    lastWornDate = o.optNullableString("lastWornDate"),
                    wearCount = o.optInt("wearCount", 0)
                )
            },
            outfits = root.optJSONArray("outfits").mapObjects { o ->
                Outfit(
                    id = o.optLong("id", 0L),
                    title = o.optString("title", ""),
                    description = o.optString("description", ""),
                    coverImagePath = o.optString("coverImagePath", ""),
                    isFavorite = o.optBoolean("isFavorite", false),
                    occasion = o.optString("occasion", "Casual"),
                    season = o.optString("season", "All Seasons"),
                    colorCombination = o.optString("colorCombination", ""),
                    dateCreated = o.optLong("dateCreated", System.currentTimeMillis()),
                    lastWornDate = o.optNullableString("lastWornDate"),
                    wearCount = o.optInt("wearCount", 0)
                )
            },
            outfitItems = root.optJSONArray("outfitItems").mapObjects { o ->
                OutfitItem(
                    id = o.optLong("id", 0L),
                    outfitId = o.optLong("outfitId", 0L),
                    clothingItemId = o.optLong("clothingItemId", 0L),
                    slotRole = o.optString("slotRole", "Top"),
                    displayOrder = o.optInt("displayOrder", 0)
                )
            },
            outfitSchedules = root.optJSONArray("outfitSchedules").mapObjects { o ->
                OutfitSchedule(
                    id = o.optLong("id", 0L),
                    dateIso = o.optString("dateIso", ""),
                    outfitId = o.optLong("outfitId", 0L),
                    occasionLabel = o.optString("occasionLabel", ""),
                    notes = o.optString("notes", ""),
                    recurrenceRule = o.optString("recurrenceRule", "None"),
                    reminderEnabled = o.optBoolean("reminderEnabled", true),
                    reminderTime = o.optString("reminderTime", "08:00")
                )
            },
            wearHistory = root.optJSONArray("wearHistory").mapObjects { o ->
                WearHistory(
                    id = o.optLong("id", 0L),
                    dateIso = o.optString("dateIso", ""),
                    outfitId = o.optNullableLong("outfitId"),
                    clothingItemId = o.optNullableLong("clothingItemId"),
                    title = o.optString("title", ""),
                    occasion = o.optString("occasion", "Casual"),
                    notes = o.optString("notes", ""),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            },
            wishlistItems = root.optJSONArray("wishlistItems").mapObjects { o ->
                WishlistItem(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", ""),
                    brand = o.optString("brand", ""),
                    category = o.optString("category", "Tops"),
                    subcategory = o.optString("subcategory", "T-shirts"),
                    color = o.optString("color", "Black"),
                    estimatedPrice = o.optDouble("estimatedPrice", 0.0),
                    storeName = o.optString("storeName", ""),
                    priority = o.optString("priority", "Medium"),
                    imagePath = o.optString("imagePath", ""),
                    notes = o.optString("notes", ""),
                    isPurchased = o.optBoolean("isPurchased", false),
                    purchasedPrice = o.optDouble("purchasedPrice", 0.0),
                    purchasedDate = o.optNullableString("purchasedDate"),
                    dateAdded = o.optLong("dateAdded", System.currentTimeMillis())
                )
            },
            collections = root.optJSONArray("collections").mapObjects { o ->
                Collection(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", ""),
                    description = o.optString("description", ""),
                    seasonTag = o.optString("seasonTag", "All Seasons"),
                    dateCreated = o.optLong("dateCreated", System.currentTimeMillis())
                )
            },
            collectionItems = root.optJSONArray("collectionItems").mapObjects { o ->
                CollectionItem(
                    id = o.optLong("id", 0L),
                    collectionId = o.optLong("collectionId", 0L),
                    clothingItemId = o.optNullableLong("clothingItemId"),
                    outfitId = o.optNullableLong("outfitId"),
                    dateAdded = o.optLong("dateAdded", System.currentTimeMillis())
                )
            },
            trips = root.optJSONArray("trips").mapObjects { o ->
                Trip(
                    id = o.optLong("id", 0L),
                    title = o.optString("title", ""),
                    destination = o.optString("destination", ""),
                    departureDate = o.optString("departureDate", ""),
                    returnDate = o.optString("returnDate", ""),
                    tripType = o.optString("tripType", "City Break"),
                    expectedWeather = o.optString("expectedWeather", "Mild & Breezy"),
                    isTemplate = o.optBoolean("isTemplate", false),
                    notes = o.optString("notes", ""),
                    dateCreated = o.optLong("dateCreated", System.currentTimeMillis())
                )
            },
            packingItems = root.optJSONArray("packingItems").mapObjects { o ->
                PackingItem(
                    id = o.optLong("id", 0L),
                    tripId = o.optLong("tripId", 0L),
                    clothingItemId = o.optNullableLong("clothingItemId"),
                    outfitId = o.optNullableLong("outfitId"),
                    label = o.optString("label", ""),
                    category = o.optString("category", "Clothing"),
                    quantity = o.optInt("quantity", 1),
                    isPacked = o.optBoolean("isPacked", false)
                )
            },
            userProfile = root.optJSONObject("userProfile")?.let { o ->
                UserProfile(
                    id = o.optInt("id", 1),
                    displayName = o.optString("displayName", ""),
                    stylePersona = o.optString("stylePersona", "Editorial Minimalist"),
                    topSize = o.optString("topSize", "M"),
                    bottomSize = o.optString("bottomSize", "30 / M"),
                    outerwearSize = o.optString("outerwearSize", "M"),
                    dressSize = o.optString("dressSize", "M"),
                    shoeSize = o.optString("shoeSize", "40 EU / 8.5 US"),
                    favoriteColors = o.optString("favoriteColors", "Black, Ivory, Beige, Lavender"),
                    preferredStyles = o.optString("preferredStyles", "Minimalist, Tailored, Smart Casual"),
                    favoriteBrands = o.optString("favoriteBrands", ""),
                    preferredOccasions = o.optString("preferredOccasions", "Work, Casual, Weekend"),
                    clothingPreferences = o.optString("clothingPreferences", "Natural fabrics, structured silhouettes, versatile neutrals"),
                    heightMeasurement = o.optString("heightMeasurement", ""),
                    chestMeasurement = o.optString("chestMeasurement", ""),
                    waistMeasurement = o.optString("waistMeasurement", ""),
                    hipsMeasurement = o.optString("hipsMeasurement", ""),
                    inseamMeasurement = o.optString("inseamMeasurement", ""),
                    monthlyShoppingBudget = o.optDouble("monthlyShoppingBudget", 350.0)
                )
            },
            reminders = root.optJSONArray("reminders").mapObjects { o ->
                Reminder(
                    id = o.optLong("id", 0L),
                    title = o.optString("title", ""),
                    message = o.optString("message", ""),
                    reminderType = o.optString("reminderType", "CUSTOM"),
                    targetDateIso = o.optString("targetDateIso", ""),
                    targetTime = o.optString("targetTime", "08:00"),
                    isEnabled = o.optBoolean("isEnabled", true),
                    relatedEntityId = o.optNullableLong("relatedEntityId")
                )
            },
            appPreferences = root.optJSONObject("appPreferences")?.let { o ->
                AppPreferences(
                    id = o.optInt("id", 1),
                    themeMode = o.optString("themeMode", "SYSTEM"),
                    accentPalette = o.optString("accentPalette", "LAVENDER"),
                    currencySymbol = o.optString("currencySymbol", "$"),
                    currencyCode = o.optString("currencyCode", "USD"),
                    measurementUnit = o.optString("measurementUnit", "CM"),
                    languageLabel = o.optString("languageLabel", "English"),
                    notifyTomorrowOutfit = o.optBoolean("notifyTomorrowOutfit", true),
                    notifyUpcomingEvents = o.optBoolean("notifyUpcomingEvents", true),
                    notifyPacking = o.optBoolean("notifyPacking", true),
                    notifyWishlist = o.optBoolean("notifyWishlist", false),
                    notifyWardrobeOrganization = o.optBoolean("notifyWardrobeOrganization", true),
                    appLockEnabled = o.optBoolean("appLockEnabled", false),
                    appLockPin = o.optString("appLockPin", ""),
                    privateMeasurementsHidden = o.optBoolean("privateMeasurementsHidden", false),
                    isWearlyProSubscribed = o.optBoolean("isWearlyProSubscribed", false),
                    activePlanId = o.optString("activePlanId", "FREE")
                )
            }
        )
    }

    private inline fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                val obj = optJSONObject(i)
                if (obj != null) add(transform(obj))
            }
        }
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key)

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)
}
