package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.*
import com.example.data.model.WardrobeCatalog
import com.example.domain.RuleBasedOutfitSuggestion
import com.example.ui.components.*
import com.example.viewmodel.AiOutfitLookupState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitsScreen(
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    collections: List<CollectionDetailed>,
    ruleSuggestions: List<RuleBasedOutfitSuggestion>,
    selectedSuggestionOccasion: String?,
    selectedSuggestionSeason: String?,
    suggestionFavoritesOnly: Boolean,
    openCreatorInitially: Boolean = false,
    onConsumeOpenCreator: () -> Unit = {},
    onUpdateSuggestionFilters: (String?, String?, Boolean) -> Unit,
    onRegenerateSuggestions: () -> Unit,
    onSaveSuggestionAsOutfit: (RuleBasedOutfitSuggestion) -> Unit,
    onSaveOutfit: (Outfit, List<Pair<Long, String>>) -> Unit,
    onDuplicateOutfit: (OutfitDetailed) -> Unit,
    onToggleOutfitFavorite: (Outfit) -> Unit,
    onDeleteOutfit: (Outfit) -> Unit,
    onMarkOutfitWorn: (Outfit) -> Unit,
    onShareOutfitImage: (OutfitDetailed) -> Unit,
    onSaveOutfitImage: (OutfitDetailed) -> Unit,
    onToggleOutfitInCollection: (Long, Long, Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    aiBlueprintState: AiOutfitLookupState = AiOutfitLookupState.Idle,
    onRequestAiBlueprint: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onOpenAiStylistChat: () -> Unit = {}
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Saved Outfits, 1 = AI & Suggestions
    var showOutfitStudioDialog by remember { mutableStateOf(false) }
    var outfitBeingEdited by remember { mutableStateOf<OutfitDetailed?>(null) }
    var outfitBeingInspected by remember { mutableStateOf<OutfitDetailed?>(null) }
    var outfitPendingDeletion by remember { mutableStateOf<Outfit?>(null) }

    var occasionFilter by remember { mutableStateOf<String?>(null) }
    var seasonFilter by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var showSavedFilters by remember { mutableStateOf(false) }
    var isRefreshingSaved by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(openCreatorInitially) {
        if (openCreatorInitially) {
            outfitBeingEdited = null
            showOutfitStudioDialog = true
            onConsumeOpenCreator()
        }
    }

    val filteredOutfits = remember(outfitsDetailed, occasionFilter, seasonFilter, favoritesOnly) {
        outfitsDetailed
            .filter { !favoritesOnly || it.outfit.isFavorite }
            .filter { occasionFilter == null || it.outfit.occasion.equals(occasionFilter, ignoreCase = true) }
            .filter {
                seasonFilter == null ||
                    it.outfit.season.equals(seasonFilter, ignoreCase = true) ||
                    it.outfit.season == "All Seasons"
            }
    }

    val hasActiveSavedFilters = occasionFilter != null || seasonFilter != null || favoritesOnly

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = "LOOKBOOK & STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Outfits",
                    style = MaterialTheme.typography.headlineLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = {
                    outfitBeingEdited = null
                    showOutfitStudioDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("open_outfit_creator_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Look", maxLines = 1, softWrap = false)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = {
                    Text(
                        text = "Saved (${outfitsDetailed.size})",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tab_saved_outfits")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = {
                    Text(
                        text = "AI & Suggestions",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tab_rule_suggestions")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeLabel = buildString {
                    if (favoritesOnly) append("Favorites")
                    if (occasionFilter != null) {
                        if (isNotEmpty()) append(" • ")
                        append(occasionFilter)
                    }
                    if (seasonFilter != null) {
                        if (isNotEmpty()) append(" • ")
                        append(seasonFilter)
                    }
                    if (isEmpty()) append("Showing ${filteredOutfits.size} outfits")
                }
                Text(
                    text = activeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasActiveSavedFilters) {
                        TextButton(
                            onClick = {
                                occasionFilter = null
                                seasonFilter = null
                                favoritesOnly = false
                            },
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Reset", maxLines = 1, softWrap = false)
                        }
                    }
                    FilledTonalButton(
                        onClick = { showSavedFilters = !showSavedFilters },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(
                            imageVector = if (showSavedFilters) Icons.Default.KeyboardArrowUp else WearlyIcons.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showSavedFilters) "Hide Filters" else "Filter", maxLines = 1, softWrap = false)
                    }
                }
            }

            AnimatedVisibility(visible = showSavedFilters) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LuxuryChip(
                        label = "All Outfits",
                        selected = !hasActiveSavedFilters,
                        onClick = {
                            occasionFilter = null
                            seasonFilter = null
                            favoritesOnly = false
                        }
                    )
                    LuxuryChip(
                        label = "Favorites",
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly }
                    )
                    WardrobeCatalog.occasions.forEach { occ ->
                        LuxuryChip(
                            label = occ,
                            selected = occasionFilter == occ,
                            onClick = { occasionFilter = if (occasionFilter == occ) null else occ }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PullToRefreshBox(
                isRefreshing = isRefreshingSaved,
                onRefresh = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isRefreshingSaved = true
                    scope.launch {
                        delay(420)
                        isRefreshingSaved = false
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                if (filteredOutfits.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EditorialEmptyStateCard(
                            icon = WearlyIcons.AutoAwesome,
                            title = "No Saved Outfits Yet",
                            subtitle = "Combine tops, bottoms, outerwear, shoes, and accessories in the Visual Outfit Creator or explore AI & Suggestions.",
                            primaryButtonText = "Open Outfit Studio",
                            onPrimaryClick = {
                                outfitBeingEdited = null
                                showOutfitStudioDialog = true
                            },
                            testTag = "outfits_empty_state"
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = WearlySpacing.navBottomPadding),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredOutfits, key = { it.outfit.id }) { detailed ->
                            SavedOutfitCard(
                                detailed = detailed,
                                onClick = { outfitBeingInspected = detailed },
                                onToggleFavorite = { onToggleOutfitFavorite(detailed.outfit) },
                                onMarkWorn = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onMarkOutfitWorn(detailed.outfit)
                                },
                                onShareImage = { onShareOutfitImage(detailed) }
                            )
                        }
                    }
                }
            }
        } else {
            // Unified scrolling for AI Blueprint + Rule-Based Discovery so nothing gets trapped on 360dp phones
            AiAndRuleDiscoveryTab(
                clothingCount = clothingItems.count { !it.isArchived },
                suggestions = ruleSuggestions,
                selectedOccasion = selectedSuggestionOccasion,
                selectedSeason = selectedSuggestionSeason,
                favoritesOnly = suggestionFavoritesOnly,
                aiBlueprintState = aiBlueprintState,
                onRequestAiBlueprint = onRequestAiBlueprint,
                onOpenAiStylistChat = onOpenAiStylistChat,
                onSaveOutfit = onSaveOutfit,
                onShowMessage = onShowMessage,
                onUpdateFilters = onUpdateSuggestionFilters,
                onRegenerate = onRegenerateSuggestions,
                onSaveSuggestion = onSaveSuggestionAsOutfit
            )
        }
    }

    // Visual Outfit Creator Studio Modal
    if (showOutfitStudioDialog) {
        OutfitStudioDialog(
            availableClothing = clothingItems.filter { !it.isArchived },
            initialOutfit = outfitBeingEdited,
            onDismiss = { showOutfitStudioDialog = false },
            onSave = { outfit, links ->
                onSaveOutfit(outfit, links)
                showOutfitStudioDialog = false
            },
            onShowMessage = onShowMessage
        )
    }

    // Inspect Saved Outfit Sheet
    outfitBeingInspected?.let { inspected ->
        val fresh = outfitsDetailed.firstOrNull { it.outfit.id == inspected.outfit.id } ?: inspected
        OutfitDetailSheet(
            detailed = fresh,
            collections = collections,
            onDismiss = { outfitBeingInspected = null },
            onEdit = {
                outfitBeingInspected = null
                outfitBeingEdited = fresh
                showOutfitStudioDialog = true
            },
            onDuplicate = {
                onDuplicateOutfit(fresh)
                outfitBeingInspected = null
            },
            onMarkWorn = { onMarkOutfitWorn(fresh.outfit) },
            onShareImage = { onShareOutfitImage(fresh) },
            onSaveImage = { onSaveOutfitImage(fresh) },
            onToggleInCollection = { collectionId, inCol ->
                onToggleOutfitInCollection(collectionId, fresh.outfit.id, inCol)
            },
            onDeleteRequest = {
                outfitBeingInspected = null
                outfitPendingDeletion = fresh.outfit
            }
        )
    }

    outfitPendingDeletion?.let { toDelete ->
        ConfirmDeletionDialog(
            title = "Delete Outfit '${toDelete.title}'?",
            message = "This outfit combination will be deleted. Your individual clothing pieces will remain in your wardrobe.",
            onConfirm = { onDeleteOutfit(toDelete) },
            onDismiss = { outfitPendingDeletion = null }
        )
    }
}

@Composable
private fun SavedOutfitCard(
    detailed: OutfitDetailed,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMarkWorn: () -> Unit,
    onShareImage: () -> Unit
) {
    WearlyElevatedCard(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("outfit_card_${detailed.outfit.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutfitCollagePreview(
                    items = detailed.items.map { it.second },
                    modifier = Modifier.size(92.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = detailed.outfit.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 4.dp)
                        )
                        AnimatedFavoriteButton(
                            isFavorite = detailed.outfit.isFavorite,
                            contentDescription = "Favorite Outfit",
                            onClick = onToggleFavorite
                        )
                    }
                    Text(
                        text = "${detailed.outfit.occasion} • ${detailed.outfit.season} • Worn ${detailed.outfit.wearCount}x",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (detailed.items.isNotEmpty()) {
                        Text(
                            text = detailed.items.joinToString(" • ") { it.second.name },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onShareImage,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", maxLines = 1, softWrap = false)
                }
                FilledTonalButton(
                    onClick = onMarkWorn,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("Wear Today", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiAndRuleDiscoveryTab(
    clothingCount: Int,
    suggestions: List<RuleBasedOutfitSuggestion>,
    selectedOccasion: String?,
    selectedSeason: String?,
    favoritesOnly: Boolean,
    aiBlueprintState: AiOutfitLookupState,
    onRequestAiBlueprint: (String, String, String, String) -> Unit,
    onOpenAiStylistChat: () -> Unit,
    onSaveOutfit: (Outfit, List<Pair<Long, String>>) -> Unit,
    onShowMessage: (String) -> Unit,
    onUpdateFilters: (String?, String?, Boolean) -> Unit,
    onRegenerate: () -> Unit,
    onSaveSuggestion: (RuleBasedOutfitSuggestion) -> Unit
) {
    var selectedMood by remember { mutableStateOf("Quiet Luxury") }
    var selectedWeather by remember { mutableStateOf("18°C Crisp Breeze") }
    val selectedColorMatch = "Tonal Champagne & Charcoal"
    var showRuleFilters by remember { mutableStateOf(false) }
    var isRefreshingRules by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    PullToRefreshBox(
        isRefreshing = isRefreshingRules,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isRefreshingRules = true
            onRegenerate()
            scope.launch {
                delay(420)
                isRefreshingRules = false
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = WearlySpacing.navBottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // AI Stylist Suggestion Generator
            item {
                WearlyElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "AI STYLIST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "AI Outfit by Mood & Weather",
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(
                                onClick = onOpenAiStylistChat,
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text("Open Chat", maxLines = 1, softWrap = false)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Quiet Luxury", "Executive Confidence", "Evening Romance", "Off-Duty Minimal").forEach { m ->
                                LuxuryChip(
                                    label = m,
                                    selected = selectedMood == m,
                                    onClick = { selectedMood = m }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("18°C Crisp Breeze", "25°C Sunlit Warmth", "12°C Rainy Trench", "8°C Winter Coat").forEach { w ->
                                LuxuryChip(
                                    label = w,
                                    selected = selectedWeather == w,
                                    onClick = { selectedWeather = w }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onRequestAiBlueprint(
                                    selectedMood,
                                    selectedOccasion ?: "Work",
                                    selectedWeather,
                                    selectedColorMatch
                                )
                            },
                            enabled = aiBlueprintState !is AiOutfitLookupState.Loading,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_ai_outfit_blueprint_btn")
                        ) {
                            Icon(WearlyIcons.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (aiBlueprintState is AiOutfitLookupState.Loading) {
                                    "Composing AI Look..."
                                } else {
                                    "Generate AI Outfit Suggestion"
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        when (aiBlueprintState) {
                            is AiOutfitLookupState.Loading -> WearlyCardSkeleton()
                            is AiOutfitLookupState.Success -> {
                                val bp = aiBlueprintState.blueprint
                                WearlyElevatedCard(
                                    shape = RoundedCornerShape(18.dp),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(bp.lookTitle, style = MaterialTheme.typography.titleLarge)
                                        Text(
                                            text = bp.editorialRationale,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Color Harmony: ${bp.colorStory}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (bp.recommendedItemNames.isNotEmpty()) {
                                            Text(
                                                text = "Pieces: ${bp.recommendedItemNames.joinToString(" • ")}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onSaveOutfit(
                                                    Outfit(
                                                        title = bp.lookTitle,
                                                        occasion = selectedOccasion ?: "Work",
                                                        season = selectedSeason ?: "All Seasons",
                                                        description = "${bp.editorialRationale} (${bp.colorStory})"
                                                    ),
                                                    emptyList()
                                                )
                                                onShowMessage("Saved '${bp.lookTitle}' to your Outfits.")
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                        ) {
                                            Text("Save AI Look to Outfits", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                            is AiOutfitLookupState.Error -> {
                                WearlyElevatedCard(
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = aiBlueprintState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        TextButton(
                                            onClick = {
                                                onRequestAiBlueprint(
                                                    selectedMood,
                                                    selectedOccasion ?: "Work",
                                                    selectedWeather,
                                                    selectedColorMatch
                                                )
                                            },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("Retry", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Offline Rule Engine Header & Collapsible Combination Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WearlyElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "OFFLINE RULE ENGINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Curated From Your Wardrobe",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Matches color harmony, occasion, season, and rotation rules locally.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = onRegenerate,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("regenerate_suggestions_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Regenerate", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = { showRuleFilters = !showRuleFilters },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showRuleFilters) Icons.Default.KeyboardArrowUp else WearlyIcons.Tune,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showRuleFilters) "Hide Filters" else "Filter Combos", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showRuleFilters) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LuxuryChip(
                                label = "All / Random Mix",
                                selected = selectedOccasion == null && selectedSeason == null && !favoritesOnly,
                                onClick = { onUpdateFilters(null, null, false) }
                            )
                            LuxuryChip(
                                label = "Favorite Combos",
                                selected = favoritesOnly,
                                onClick = { onUpdateFilters(selectedOccasion, selectedSeason, !favoritesOnly) }
                            )
                            listOf("Casual", "Formal", "Work", "Party", "Sports").forEach { occ ->
                                LuxuryChip(
                                    label = "$occ Combos",
                                    selected = selectedOccasion == occ,
                                    onClick = {
                                        val nextOcc = if (selectedOccasion == occ) null else occ
                                        onUpdateFilters(nextOcc, selectedSeason, favoritesOnly)
                                    }
                                )
                            }
                            listOf("Spring", "Summer", "Autumn", "Winter").forEach { sea ->
                                LuxuryChip(
                                    label = "$sea Season",
                                    selected = selectedSeason == sea,
                                    onClick = {
                                        val nextSea = if (selectedSeason == sea) null else sea
                                        onUpdateFilters(selectedOccasion, nextSea, favoritesOnly)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (clothingCount == 0 || suggestions.isEmpty()) {
                item {
                    EditorialEmptyStateCard(
                        icon = WearlyIcons.Style,
                        title = if (clothingCount == 0) "Add Wardrobe Pieces First" else "No Rule Combinations Matched",
                        subtitle = if (clothingCount == 0) {
                            "Add tops, bottoms, and shoes in your Digital Wardrobe so the rule engine can suggest color-harmonized outfits."
                        } else {
                            "Try switching to 'All / Random Mix' or adding more items for the selected occasion and season."
                        },
                        primaryButtonText = "Reset Rule Filters",
                        onPrimaryClick = { onUpdateFilters(null, null, false) },
                        testTag = "suggestions_empty_state"
                    )
                }
            } else {
                items(suggestions, key = { it.id }) { suggestion ->
                    WearlyElevatedCard(
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = "${suggestion.occasion.uppercase()} • ${suggestion.matchScore}% MATCH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = suggestion.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onSaveSuggestion(suggestion) },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(WearlyIcons.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Look", maxLines = 1, softWrap = false)
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                suggestion.itemsWithRoles.forEach { (piece, role) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(88.dp)
                                    ) {
                                        GarmentThumbnailBox(
                                            photoPath = piece.thumbnailPath.ifEmpty { piece.mainPhotoPath },
                                            colorName = piece.color,
                                            category = piece.category,
                                            contentDescription = piece.name,
                                            modifier = Modifier.size(78.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = role.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = piece.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                suggestion.ruleExplanation.forEach { ruleText ->
                                    Text(
                                        text = "✓ $ruleText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutfitStudioDialog(
    availableClothing: List<ClothingItem>,
    initialOutfit: OutfitDetailed?,
    onDismiss: () -> Unit,
    onSave: (Outfit, List<Pair<Long, String>>) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var title by remember { mutableStateOf(initialOutfit?.outfit?.title ?: "") }
    var description by remember { mutableStateOf(initialOutfit?.outfit?.description ?: "") }
    var occasion by remember { mutableStateOf(initialOutfit?.outfit?.occasion ?: "Casual") }
    var season by remember { mutableStateOf(initialOutfit?.outfit?.season ?: "All Seasons") }
    var isFavorite by remember { mutableStateOf(initialOutfit?.outfit?.isFavorite ?: false) }

    var selectedCanvasItems by remember {
        mutableStateOf(
            initialOutfit?.items?.map { (link, item) -> item to link.slotRole } ?: emptyList()
        )
    }

    var activeRoleSlotFilter by remember { mutableStateOf("Top") }

    val colorComboSummary = remember(selectedCanvasItems) {
        selectedCanvasItems.map { it.first.color }.distinct().joinToString(" + ")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialOutfit == null) "Visual Outfit Studio" else "Edit '${initialOutfit.outfit.title}'",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Visual Canvas Preview
                    Text(
                        text = "VISUAL OUTFIT CANVAS (${selectedCanvasItems.size} PIECES)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    WearlyElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (selectedCanvasItems.isEmpty()) {
                                Text(
                                    text = "Select pieces below (Top, Bottom, Outerwear, Shoes, Accessories, Bag) to assemble your outfit canvas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                OutfitCollagePreview(
                                    items = selectedCanvasItems.map { it.first },
                                    modifier = Modifier
                                        .size(116.dp)
                                        .align(Alignment.CenterHorizontally)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    selectedCanvasItems.forEachIndexed { index, (item, role) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${index + 1}. [$role] ${item.name}",
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (index > 0) {
                                                    IconButton(
                                                        onClick = {
                                                            val mutable = selectedCanvasItems.toMutableList()
                                                            val tmp = mutable[index - 1]
                                                            mutable[index - 1] = mutable[index]
                                                            mutable[index] = tmp
                                                            selectedCanvasItems = mutable
                                                        },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                                if (index < selectedCanvasItems.lastIndex) {
                                                    IconButton(
                                                        onClick = {
                                                            val mutable = selectedCanvasItems.toMutableList()
                                                            val tmp = mutable[index + 1]
                                                            mutable[index + 1] = mutable[index]
                                                            mutable[index] = tmp
                                                            selectedCanvasItems = mutable
                                                        },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        selectedCanvasItems = selectedCanvasItems.filterIndexed { i, _ -> i != index }
                                                    },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Remove Item", modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                if (colorComboSummary.isNotBlank()) {
                                    Text(
                                        text = "Color Palette: $colorComboSummary",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Pick Slot Role & Wardrobe Items
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Slot to Add From Wardrobe", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.slotRoles.forEach { role ->
                                LuxuryChip(
                                    label = role,
                                    selected = activeRoleSlotFilter == role,
                                    onClick = { activeRoleSlotFilter = role }
                                )
                            }
                        }

                        val slotMatchingItems = remember(availableClothing, activeRoleSlotFilter) {
                            availableClothing.filter { item ->
                                val defaultRole = WardrobeCatalog.defaultRoleForCategory(item.category, item.subcategory)
                                activeRoleSlotFilter == "Additional" || defaultRole == activeRoleSlotFilter
                            }.ifEmpty { availableClothing }
                        }

                        if (slotMatchingItems.isEmpty()) {
                            Text(
                                text = "No clothing pieces in your wardrobe yet. Add items in the Closet tab first.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                slotMatchingItems.forEach { piece ->
                                    val isSelected = selectedCanvasItems.any { it.first.id == piece.id }
                                    WearlyElevatedCard(
                                        shape = RoundedCornerShape(14.dp),
                                        border = if (isSelected) {
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            null
                                        },
                                        shadowElevation = 1.dp,
                                        onClick = {
                                            selectedCanvasItems = if (isSelected) {
                                                selectedCanvasItems.filterNot { it.first.id == piece.id }
                                            } else {
                                                selectedCanvasItems + (piece to activeRoleSlotFilter)
                                            }
                                        },
                                        modifier = Modifier.width(106.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            GarmentThumbnailBox(
                                                photoPath = piece.thumbnailPath.ifEmpty { piece.mainPhotoPath },
                                                colorName = piece.color,
                                                category = piece.category,
                                                contentDescription = piece.name,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(72.dp),
                                                cornerRadius = 8.dp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = piece.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Outfit Title *") },
                        placeholder = { Text("e.g., Autumn Gallery Opening") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("outfit_title_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description / Styling Notes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Occasion", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.occasions.forEach { occ ->
                                LuxuryChip(
                                    label = occ,
                                    selected = occasion == occ,
                                    onClick = { occasion = occ }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Season", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.seasons.forEach { sea ->
                                LuxuryChip(
                                    label = sea,
                                    selected = season == sea,
                                    onClick = { season = sea }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Favorite Outfit", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = isFavorite, onCheckedChange = { isFavorite = it })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            val trimmedTitle = title.trim()
                            if (trimmedTitle.isEmpty()) {
                                onShowMessage("Please enter an outfit title.")
                                return@Button
                            }
                            if (selectedCanvasItems.isEmpty()) {
                                onShowMessage("Please select at least one clothing piece from your wardrobe.")
                                return@Button
                            }
                            val cover = selectedCanvasItems.firstOrNull()?.first?.mainPhotoPath.orEmpty()
                            val baseOutfit = initialOutfit?.outfit ?: Outfit(title = trimmedTitle)
                            val savedOutfit = baseOutfit.copy(
                                title = trimmedTitle,
                                description = description.trim(),
                                coverImagePath = cover,
                                isFavorite = isFavorite,
                                occasion = occasion,
                                season = season,
                                colorCombination = colorComboSummary
                            )
                            val links = selectedCanvasItems.map { it.first.id to it.second }
                            onSave(savedOutfit, links)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_outfit_button")
                    ) {
                        Text("Save Outfit", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutfitDetailSheet(
    detailed: OutfitDetailed,
    collections: List<CollectionDetailed>,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onMarkWorn: () -> Unit,
    onShareImage: () -> Unit,
    onSaveImage: () -> Unit,
    onToggleInCollection: (Long, Boolean) -> Unit,
    onDeleteRequest: () -> Unit
) {
    var showCollectionsSection by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutfitCollagePreview(
                    items = detailed.items.map { it.second },
                    modifier = Modifier.size(104.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${detailed.outfit.occasion.uppercase()} • ${detailed.outfit.season.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = detailed.outfit.title,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (detailed.outfit.colorCombination.isNotBlank()) {
                        Text(
                            text = "Palette: ${detailed.outfit.colorCombination}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onMarkWorn,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Mark Worn (${detailed.outfit.wearCount}x)", maxLines = 1, softWrap = false)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onShareImage,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Image", maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onSaveImage,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(WearlyIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Device", maxLines = 1, softWrap = false)
                }
            }

            if (detailed.outfit.description.isNotBlank()) {
                Text(
                    text = detailed.outfit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("Included Wardrobe Pieces (${detailed.items.size})", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                detailed.items.forEach { (link, item) ->
                    WearlyElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentThumbnailBox(
                                photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                                colorName = item.color,
                                category = item.category,
                                contentDescription = item.name,
                                modifier = Modifier.size(48.dp),
                                cornerRadius = 8.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = link.slotRole.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(text = item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${item.color} • ${item.subcategory}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (collections.isNotEmpty()) {
                WearlyExpandableSectionCard(
                    title = "Collections",
                    subtitle = "${collections.count { col -> col.outfits.any { it.id == detailed.outfit.id } }} selected",
                    expanded = showCollectionsSection,
                    onToggle = { showCollectionsSection = !showCollectionsSection }
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        collections.forEach { col ->
                            val inCol = col.outfits.any { it.id == detailed.outfit.id }
                            LuxuryChip(
                                label = col.collection.name,
                                selected = inCol,
                                onClick = { onToggleInCollection(col.collection.id, inCol) }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Edit Look", maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onDuplicate,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Duplicate", maxLines = 1, softWrap = false)
                }
            }
            TextButton(
                onClick = onDeleteRequest,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("Delete Outfit", maxLines = 1, softWrap = false)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

