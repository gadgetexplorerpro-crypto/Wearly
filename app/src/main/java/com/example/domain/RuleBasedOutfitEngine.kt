package com.example.domain

import com.example.data.local.ClothingItem
import com.example.data.local.OutfitDetailed
import com.example.data.local.WearHistory
import com.example.data.model.WardrobeCatalog
import kotlin.random.Random

data class RuleBasedOutfitSuggestion(
    val id: String,
    val title: String,
    val occasion: String,
    val season: String,
    val itemsWithRoles: List<Pair<ClothingItem, String>>,
    val colorHarmonySummary: String,
    val ruleExplanation: List<String>,
    val matchScore: Int
)

object RuleBasedOutfitEngine {

    /**
     * Generates transparent, rule-based outfit combinations using the user's real wardrobe items.
     * No AI or external network is used. Rules evaluate:
     * 1. Category & role completeness (Top + Bottom + Footwear, or One-piece Dress/Outfit + Footwear, plus optional Outerwear/Accessories/Bag)
     * 2. Color harmony & neutral compatibility (via WardrobeCatalog)
     * 3. Season & occasion matching
     * 4. Favorite status bonus
     * 5. Recency penalty (avoids repeatedly suggesting recently worn items)
     */
    fun generateSuggestions(
        allItems: List<ClothingItem>,
        savedOutfits: List<OutfitDetailed>,
        recentHistory: List<WearHistory>,
        targetOccasion: String?,
        targetSeason: String?,
        favoritesOnly: Boolean = false,
        randomizeSeed: Long = System.currentTimeMillis(),
        maxResults: Int = 8
    ): List<RuleBasedOutfitSuggestion> {
        val activeItems = allItems.filter { !it.isArchived }.let { list ->
            if (favoritesOnly) list.filter { it.isFavorite } else list
        }
        if (activeItems.isEmpty()) return emptyList()

        val random = Random(randomizeSeed)
        val recentlyWornItemIds = recentHistory.take(10).mapNotNull { it.clothingItemId }.toSet()
        val recentlyWornOutfitIds = recentHistory.take(6).mapNotNull { it.outfitId }.toSet()

        val tops = activeItems.filter { it.category == "Tops" }.shuffled(random)
        val bottoms = activeItems.filter { it.category == "Bottoms" }.shuffled(random)
        val dresses = activeItems.filter { it.category == "Dresses and outfits" }.shuffled(random)
        val outerwearList = activeItems.filter { it.category == "Outerwear" }.shuffled(random)
        val footwearList = activeItems.filter { it.category == "Footwear" }.shuffled(random)
        val accessories = activeItems.filter { it.category == "Accessories" }.shuffled(random)

        val candidates = mutableListOf<RuleBasedOutfitSuggestion>()

        // 1. Two-piece combinations (Top + Bottom + optional Footwear + optional Outerwear + optional Accessory)
        for (top in tops.take(10)) {
            for (bottom in bottoms.take(10)) {
                if (!isOccasionCompatible(top, bottom, targetOccasion)) continue
                if (!isSeasonCompatible(top, bottom, targetSeason)) continue
                if (!WardrobeCatalog.areColorsCompatible(top.color, bottom.color)) continue

                val chosenList = mutableListOf<Pair<ClothingItem, String>>()
                chosenList.add(top to "Top")
                chosenList.add(bottom to "Bottom")

                val effectiveSeason = targetSeason ?: inferSeason(top.season, bottom.season)
                val effectiveOccasion = targetOccasion ?: top.occasion

                // Pick compatible footwear if available
                val matchingShoe = footwearList.firstOrNull { shoe ->
                    WardrobeCatalog.areColorsCompatible(shoe.color, top.color) &&
                        WardrobeCatalog.areColorsCompatible(shoe.color, bottom.color) &&
                        matchesOccasionOrNeutral(shoe.occasion, effectiveOccasion)
                } ?: footwearList.firstOrNull()

                if (matchingShoe != null) {
                    chosenList.add(matchingShoe to "Shoes")
                }

                // Pick outerwear if season is Autumn/Winter/Spring or if outerwear matches occasion
                val needsLayer = effectiveSeason in listOf("Autumn", "Winter", "Spring") ||
                    effectiveOccasion in listOf("Formal", "Work")
                if (needsLayer && outerwearList.isNotEmpty()) {
                    val matchingLayer = outerwearList.firstOrNull { layer ->
                        WardrobeCatalog.areColorsCompatible(layer.color, top.color) &&
                            WardrobeCatalog.areColorsCompatible(layer.color, bottom.color)
                    }
                    if (matchingLayer != null) {
                        chosenList.add(matchingLayer to "Outerwear")
                    }
                }

                // Pick a complementary accessory or bag
                val matchingAcc = accessories.firstOrNull { acc ->
                    WardrobeCatalog.areColorsCompatible(acc.color, top.color)
                }
                if (matchingAcc != null) {
                    val role = if (matchingAcc.subcategory.equals("Bags", ignoreCase = true)) "Bag" else "Accessories"
                    chosenList.add(matchingAcc to role)
                }

                val suggestion = buildScoredSuggestion(
                    itemsWithRoles = chosenList,
                    targetOccasion = effectiveOccasion,
                    targetSeason = effectiveSeason,
                    recentlyWornItemIds = recentlyWornItemIds,
                    savedOutfits = savedOutfits,
                    recentlyWornOutfitIds = recentlyWornOutfitIds
                )
                candidates.add(suggestion)
            }
        }

        // 2. One-piece Dress / Jumpsuit / Traditional combinations
        for (dress in dresses.take(8)) {
            if (targetOccasion != null && !matchesOccasionOrNeutral(dress.occasion, targetOccasion)) continue
            if (targetSeason != null && !matchesSeasonOrAll(dress.season, targetSeason)) continue

            val chosenList = mutableListOf<Pair<ClothingItem, String>>()
            chosenList.add(dress to "Top")

            val effectiveOccasion = targetOccasion ?: dress.occasion
            val effectiveSeason = targetSeason ?: dress.season

            val matchingShoe = footwearList.firstOrNull { shoe ->
                WardrobeCatalog.areColorsCompatible(shoe.color, dress.color)
            } ?: footwearList.firstOrNull()
            if (matchingShoe != null) {
                chosenList.add(matchingShoe to "Shoes")
            }

            val matchingAcc = accessories.firstOrNull { acc ->
                WardrobeCatalog.areColorsCompatible(acc.color, dress.color)
            }
            if (matchingAcc != null) {
                val role = if (matchingAcc.subcategory.equals("Bags", ignoreCase = true)) "Bag" else "Accessories"
                chosenList.add(matchingAcc to role)
            }

            candidates.add(
                buildScoredSuggestion(
                    itemsWithRoles = chosenList,
                    targetOccasion = effectiveOccasion,
                    targetSeason = effectiveSeason,
                    recentlyWornItemIds = recentlyWornItemIds,
                    savedOutfits = savedOutfits,
                    recentlyWornOutfitIds = recentlyWornOutfitIds
                )
            )
        }

        // 3. Fallback if user only has partial categories (e.g. only 1-2 items added so far)
        if (candidates.isEmpty() && activeItems.isNotEmpty()) {
            val filtered = activeItems.filter { item ->
                (targetOccasion == null || matchesOccasionOrNeutral(item.occasion, targetOccasion)) &&
                    (targetSeason == null || matchesSeasonOrAll(item.season, targetSeason))
            }.ifEmpty { activeItems }

            val groupedByRole = filtered.groupBy {
                WardrobeCatalog.defaultRoleForCategory(it.category, it.subcategory)
            }
            val partialCombo = groupedByRole.mapNotNull { (role, list) ->
                list.randomOrNull(random)?.let { it to role }
            }
            if (partialCombo.isNotEmpty()) {
                candidates.add(
                    buildScoredSuggestion(
                        itemsWithRoles = partialCombo,
                        targetOccasion = targetOccasion ?: partialCombo.first().first.occasion,
                        targetSeason = targetSeason ?: partialCombo.first().first.season,
                        recentlyWornItemIds = recentlyWornItemIds,
                        savedOutfits = savedOutfits,
                        recentlyWornOutfitIds = recentlyWornOutfitIds
                    )
                )
            }
        }

        return candidates
            .distinctBy { suggestion ->
                suggestion.itemsWithRoles.map { it.first.id }.sorted().joinToString("-")
            }
            .sortedByDescending { it.matchScore }
            .take(maxResults)
    }

    private fun buildScoredSuggestion(
        itemsWithRoles: List<Pair<ClothingItem, String>>,
        targetOccasion: String,
        targetSeason: String,
        recentlyWornItemIds: Set<Long>,
        savedOutfits: List<OutfitDetailed>,
        recentlyWornOutfitIds: Set<Long>
    ): RuleBasedOutfitSuggestion {
        val items = itemsWithRoles.map { it.first }
        var score = 65
        val reasons = mutableListOf<String>()

        // Color harmony rule
        val distinctColors = items.map { it.color }.distinct()
        val colorComboText = distinctColors.joinToString(" + ")
        score += 12
        reasons.add("Color palette: $colorComboText harmonious pairing")

        // Occasion match rule
        val occasionMatches = items.count { it.occasion.equals(targetOccasion, ignoreCase = true) }
        if (occasionMatches > 0) {
            score += (occasionMatches * 5).coerceAtMost(15)
            reasons.add("Occasion rule: Tailored for $targetOccasion (${occasionMatches}/${items.size} items aligned)")
        }

        // Season match rule
        val seasonMatches = items.count {
            it.season.equals(targetSeason, ignoreCase = true) ||
                it.season.equals("All Seasons", ignoreCase = true)
        }
        if (seasonMatches == items.size) {
            score += 8
            reasons.add("Season rule: 100% weather-ready for $targetSeason")
        }

        // Favorites boost
        val favoriteCount = items.count { it.isFavorite }
        if (favoriteCount > 0) {
            score += (favoriteCount * 4).coerceAtMost(10)
            reasons.add("Favorites boost: Includes $favoriteCount starred wardrobe piece(s)")
        }

        // Rotation / recency rule
        val freshItemsCount = items.count { it.id !in recentlyWornItemIds }
        if (freshItemsCount == items.size) {
            score += 10
            reasons.add("Wardrobe rotation: Prioritizes pieces not worn recently")
        } else {
            score -= (items.size - freshItemsCount) * 6
        }

        // Check if identical to a recently worn saved outfit
        val itemIdSet = items.map { it.id }.toSet()
        val matchingSavedOutfit = savedOutfits.firstOrNull { saved ->
            saved.items.map { it.second.id }.toSet() == itemIdSet
        }
        if (matchingSavedOutfit != null && matchingSavedOutfit.outfit.id in recentlyWornOutfitIds) {
            score -= 20
            reasons.add("Note: Similar to recently worn '${matchingSavedOutfit.outfit.title}'")
        }

        val leadPiece = items.firstOrNull()?.name ?: "Curated Ensemble"
        val secondPiece = items.getOrNull(1)?.name
        val title = if (secondPiece != null) {
            "$targetOccasion: $leadPiece & $secondPiece"
        } else {
            "$targetOccasion $leadPiece Look"
        }

        return RuleBasedOutfitSuggestion(
            id = items.map { it.id }.joinToString("_"),
            title = title,
            occasion = targetOccasion,
            season = targetSeason,
            itemsWithRoles = itemsWithRoles,
            colorHarmonySummary = colorComboText,
            ruleExplanation = reasons,
            matchScore = score.coerceIn(40, 99)
        )
    }

    private fun isOccasionCompatible(a: ClothingItem, b: ClothingItem, targetOccasion: String?): Boolean {
        if (targetOccasion != null) {
            return matchesOccasionOrNeutral(a.occasion, targetOccasion) &&
                matchesOccasionOrNeutral(b.occasion, targetOccasion)
        }
        if (a.occasion.equals(b.occasion, ignoreCase = true)) return true
        val smartCasualPool = setOf("Casual", "Weekend", "Work", "Travel")
        return a.occasion in smartCasualPool && b.occasion in smartCasualPool
    }

    private fun matchesOccasionOrNeutral(itemOccasion: String, target: String): Boolean {
        if (itemOccasion.equals(target, ignoreCase = true)) return true
        if (target in listOf("Casual", "Weekend", "Travel") && itemOccasion in listOf("Casual", "Weekend", "Travel")) return true
        if (target in listOf("Work", "Formal") && itemOccasion in listOf("Work", "Formal")) return true
        return false
    }

    private fun isSeasonCompatible(a: ClothingItem, b: ClothingItem, targetSeason: String?): Boolean {
        if (targetSeason != null) {
            return matchesSeasonOrAll(a.season, targetSeason) &&
                matchesSeasonOrAll(b.season, targetSeason)
        }
        if (a.season == "All Seasons" || b.season == "All Seasons") return true
        return a.season.equals(b.season, ignoreCase = true)
    }

    private fun matchesSeasonOrAll(itemSeason: String, target: String): Boolean {
        if (target.equals("All Seasons", ignoreCase = true)) return true
        if (itemSeason.equals("All Seasons", ignoreCase = true)) return true
        return itemSeason.equals(target, ignoreCase = true)
    }

    private fun inferSeason(seasonA: String, seasonB: String): String {
        return if (seasonA != "All Seasons") seasonA else seasonB
    }
}
