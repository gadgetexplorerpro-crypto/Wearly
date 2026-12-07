package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.repository.WearlyBackupJsonCodec
import com.example.data.repository.WearlyRepository
import com.example.domain.RuleBasedOutfitEngine
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: WearlyDatabase
    private lateinit var dao: WearlyDao
    private lateinit var repository: WearlyRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, WearlyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.wearlyDao()
        repository = WearlyRepository(context, dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read app name from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Wearly", appName)
    }

    @Test
    fun `test clothing crud, outfit creation, wear count update and duplicate prevention`() = runBlocking {
        val topId = repository.saveClothingItem(
            ClothingItem(
                name = "Ivory Silk Blouse",
                category = "Tops",
                subcategory = "Blouses",
                color = "Ivory",
                season = "Spring",
                occasion = "Work",
                purchasePrice = 120.0
            )
        )
        val bottomId = repository.saveClothingItem(
            ClothingItem(
                name = "Tailored Camel Trousers",
                category = "Bottoms",
                subcategory = "Trousers",
                color = "Camel",
                season = "Spring",
                occasion = "Work",
                purchasePrice = 160.0
            )
        )
        val shoeId = repository.saveClothingItem(
            ClothingItem(
                name = "Black Leather Loafers",
                category = "Footwear",
                subcategory = "Formal shoes",
                color = "Black",
                season = "All Seasons",
                occasion = "Work",
                purchasePrice = 200.0
            )
        )

        // Verify zero-wear cost per wear safety
        val initialTop = dao.getClothingItemById(topId)!!
        assertEquals(0, initialTop.wearCount)
        assertEquals(120.0, initialTop.costPerWear, 0.01)

        // Create an outfit combining the 3 pieces
        val outfitId = repository.saveOutfitWithItems(
            outfit = Outfit(
                title = "Editorial Office Look",
                occasion = "Work",
                season = "Spring",
                colorCombination = "Ivory + Camel + Black"
            ),
            items = listOf(
                topId to "Top",
                bottomId to "Bottom",
                shoeId to "Shoes"
            )
        )

        // Mark outfit as worn on 2026-12-04
        val firstWearSuccess = repository.recordOutfitWorn(outfitId, "2026-12-04", "Client meeting")
        assertTrue(firstWearSuccess)

        // Accidental duplicate wear on the same date must be prevented
        val duplicateWearAttempt = repository.recordOutfitWorn(outfitId, "2026-12-04", "Duplicate click")
        assertFalse(duplicateWearAttempt)

        // Verify clothing wear counts updated to 1
        val wornTop = dao.getClothingItemById(topId)!!
        assertEquals(1, wornTop.wearCount)
        assertEquals("2026-12-04", wornTop.lastWornDate)
        assertEquals(120.0, wornTop.costPerWear, 0.01)

        // Mark outfit worn on a second date and verify cost-per-wear halves
        val secondWearSuccess = repository.recordOutfitWorn(outfitId, "2026-12-05", "Follow-up")
        assertTrue(secondWearSuccess)
        val twiceWornTop = dao.getClothingItemById(topId)!!
        assertEquals(2, twiceWornTop.wearCount)
        assertEquals(60.0, twiceWornTop.costPerWear, 0.01)

        // Verify rule-based suggestion engine builds valid combinations
        val allClothes = dao.getAllClothingItemsOnce()
        val suggestions = RuleBasedOutfitEngine.generateSuggestions(
            allItems = allClothes,
            savedOutfits = emptyList(),
            recentHistory = emptyList(),
            targetOccasion = "Work",
            targetSeason = "Spring"
        )
        assertTrue(suggestions.isNotEmpty())
        assertEquals("Work", suggestions.first().occasion)
    }

    @Test
    fun `test wishlist purchase moves item into wardrobe and backup restore works`() = runBlocking {
        val wishId = repository.saveWishlistItem(
            WishlistItem(
                name = "Cashmere Overcoat",
                brand = "Atelier Milan",
                category = "Outerwear",
                subcategory = "Coats",
                color = "Charcoal",
                estimatedPrice = 340.0,
                priority = "High"
            )
        )

        val newClothingId = repository.movePurchasedWishlistToWardrobe(
            wishlistId = wishId,
            finalPrice = 325.0,
            purchaseDateIso = "2026-12-04"
        )
        assertNotNull(newClothingId)

        val importedClothing = dao.getClothingItemById(newClothingId!!)
        assertNotNull(importedClothing)
        assertEquals("Cashmere Overcoat", importedClothing!!.name)
        assertEquals(325.0, importedClothing.purchasePrice, 0.01)

        // Test JSON Backup and Restore
        val jsonBackup = repository.createBackupJsonString()
        assertTrue(jsonBackup.contains("Cashmere Overcoat"))

        repository.deleteAllPersonalData()
        assertEquals(0, dao.getAllClothingItemsOnce().size)

        val restoreResult = repository.restoreFromBackupJsonString(jsonBackup)
        assertTrue(restoreResult.isSuccess)
        assertEquals(1, dao.getAllClothingItemsOnce().size)
    }

    @Test
    fun `backup payload serializes and deserializes cleanly with WearlyBackupJsonCodec`() {
        val original = WearlyBackupPayload(
            clothingItems = listOf(
                ClothingItem(
                    id = 1,
                    name = "Cashmere Sweater",
                    category = "Tops",
                    subcategory = "Sweaters",
                    color = "Beige",
                    purchasePrice = 240.0,
                    lastWornDate = null
                )
            ),
            outfits = listOf(
                Outfit(id = 2, title = "Paris Weekend", occasion = "Weekend", season = "Autumn")
            ),
            userProfile = UserProfile(displayName = "Elena", topSize = "S")
        )

        val json = WearlyBackupJsonCodec.encode(original)
        val restored = WearlyBackupJsonCodec.decode(json)
        assertEquals(1, restored.clothingItems.size)
        assertEquals("Cashmere Sweater", restored.clothingItems.first().name)
        assertNull(restored.clothingItems.first().lastWornDate)
        assertEquals("Paris Weekend", restored.outfits.first().title)
        assertEquals("Elena", restored.userProfile?.displayName)
    }
}
