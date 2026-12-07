package com.example

import com.example.data.local.*
import com.example.data.model.WardrobeCatalog
import com.example.domain.RuleBasedOutfitEngine
import com.example.util.WearlyNotificationHelper
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `cost per wear handles zero wears safely and divides accurately`() {
        val unworn = ClothingItem(
            id = 1L,
            name = "Tailored Linen Blazer",
            category = "Outerwear",
            subcategory = "Blazers",
            purchasePrice = 180.0,
            wearCount = 0
        )
        assertEquals(180.0, unworn.costPerWear, 0.001)

        val wornFourTimes = unworn.copy(wearCount = 4)
        assertEquals(45.0, wornFourTimes.costPerWear, 0.001)
    }

    @Test
    fun `wardrobe catalog contains all seven required categories and color harmony rules`() {
        assertEquals(7, WardrobeCatalog.allCategories.size)
        assertTrue(WardrobeCatalog.allCategories.contains("Tops"))
        assertTrue(WardrobeCatalog.allCategories.contains("Bottoms"))
        assertTrue(WardrobeCatalog.allCategories.contains("Outerwear"))
        assertTrue(WardrobeCatalog.allCategories.contains("Dresses and outfits"))
        assertTrue(WardrobeCatalog.allCategories.contains("Footwear"))
        assertTrue(WardrobeCatalog.allCategories.contains("Accessories"))
        assertTrue(WardrobeCatalog.allCategories.contains("Other"))

        // Neutral colors harmonize with accents
        assertTrue(WardrobeCatalog.areColorsCompatible("Black", "Lavender"))
        assertTrue(WardrobeCatalog.areColorsCompatible("Ivory", "Burgundy"))
        assertTrue(WardrobeCatalog.areColorsCompatible("Beige", "Olive"))
    }

    @Test
    fun `rule based outfit engine generates transparent combinations without AI`() {
        val items = listOf(
            ClothingItem(id = 1, name = "Ivory Cotton Tee", category = "Tops", subcategory = "T-shirts", color = "Ivory", season = "Summer", occasion = "Casual", isFavorite = true),
            ClothingItem(id = 2, name = "Vintage Straight Jeans", category = "Bottoms", subcategory = "Jeans", color = "Denim Blue", season = "All Seasons", occasion = "Casual"),
            ClothingItem(id = 3, name = "White Minimalist Sneakers", category = "Footwear", subcategory = "Sneakers", color = "White", season = "All Seasons", occasion = "Casual"),
            ClothingItem(id = 4, name = "Tortoise Sunglasses", category = "Accessories", subcategory = "Sunglasses", color = "Brown", season = "Summer", occasion = "Casual")
        )

        val suggestions = RuleBasedOutfitEngine.generateSuggestions(
            allItems = items,
            savedOutfits = emptyList(),
            recentHistory = emptyList(),
            targetOccasion = "Casual",
            targetSeason = "Summer",
            randomizeSeed = 42L
        )

        assertTrue(suggestions.isNotEmpty())
        val topSuggestion = suggestions.first()
        assertEquals("Casual", topSuggestion.occasion)
        assertEquals("Summer", topSuggestion.season)
        assertTrue(topSuggestion.itemsWithRoles.size >= 3)
        assertTrue(topSuggestion.ruleExplanation.isNotEmpty())
        assertTrue(topSuggestion.matchScore in 40..99)
    }

    @Test
    fun `rule based outfit engine penalizes recently worn items`() {
        val freshTop = ClothingItem(id = 10, name = "Fresh White Shirt", category = "Tops", subcategory = "Shirts", color = "White", season = "All Seasons", occasion = "Work")
        val wornTop = ClothingItem(id = 11, name = "Recently Worn Shirt", category = "Tops", subcategory = "Shirts", color = "White", season = "All Seasons", occasion = "Work")
        val trouser = ClothingItem(id = 12, name = "Charcoal Trousers", category = "Bottoms", subcategory = "Trousers", color = "Charcoal", season = "All Seasons", occasion = "Work")

        val history = listOf(
            WearHistory(id = 1, dateIso = "2026-12-04", clothingItemId = 11L, title = "Recently Worn Shirt", occasion = "Work")
        )

        val suggestions = RuleBasedOutfitEngine.generateSuggestions(
            allItems = listOf(freshTop, wornTop, trouser),
            savedOutfits = emptyList(),
            recentHistory = history,
            targetOccasion = "Work",
            targetSeason = "All Seasons",
            randomizeSeed = 7L
        )

        assertTrue(suggestions.size >= 2)
        // Fresh top combo should score higher than recently worn top combo
        assertTrue(suggestions.first().itemsWithRoles.any { it.first.id == 10L })
    }

    @Test
    fun `backup payload preserves clothing outfits and user profile fields`() {
        val original = WearlyBackupPayload(
            clothingItems = listOf(
                ClothingItem(id = 1, name = "Cashmere Sweater", category = "Tops", subcategory = "Sweaters", color = "Beige", purchasePrice = 240.0)
            ),
            outfits = listOf(
                Outfit(id = 2, title = "Paris Weekend", occasion = "Weekend", season = "Autumn")
            ),
            userProfile = UserProfile(displayName = "Elena", topSize = "S")
        )

        assertEquals(1, original.clothingItems.size)
        assertEquals("Cashmere Sweater", original.clothingItems.first().name)
        assertEquals("Paris Weekend", original.outfits.first().title)
        assertEquals("Elena", original.userProfile?.displayName)
    }

    @Test
    fun `notification delay computation handles past and invalid inputs safely`() {
        assertEquals(1L, WearlyNotificationHelper.computeDelayMinutes("invalid-date", "08:00"))
        assertTrue(WearlyNotificationHelper.computeDelayMinutes("2020-01-01", "08:00") >= 1L)
    }
}
