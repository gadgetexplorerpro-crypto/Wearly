package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.WardrobeCatalog
import com.example.domain.RuleBasedOutfitSuggestion
import com.example.ui.components.*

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
    onShowMessage: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Saved Outfits, 1 = Rule-Based Discovery
    var showOutfitStudioDialog by remember { mutableStateOf(false) }
    var outfitBeingEdited by remember { mutableStateOf<OutfitDetailed?>(null) }
    var outfitBeingInspected by remember { mutableStateOf<OutfitDetailed?>(null) }
    var outfitPendingDeletion by remember { mutableStateOf<Outfit?>(null) }

    var occasionFilter by remember { mutableStateOf<String?>(null) }
    var seasonFilter by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LOOKBOOK & STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Outfits & Style Discovery",
                    style = MaterialTheme.typography.displaySmall
                )
            }
            Button(
                onClick = {
                    outfitBeingEdited = null
                    showOutfitStudioDialog = true
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("open_outfit_creator_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Create Look")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Saved Outfits (${outfitsDetailed.size})") },
                modifier = Modifier.testTag("tab_saved_outfits")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Rule-Based Suggestions") },
                modifier = Modifier.testTag("tab_rule_suggestions")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeTab == 0) {
            // Filter bar for Saved Outfits
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = occasionFilter == null && seasonFilter == null && !favoritesOnly,
                    onClick = {
                        occasionFilter = null
                        seasonFilter = null
                        favoritesOnly = false
                    },
                    label = { Text("All Outfits") }
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("Favorites") }
                )
                WardrobeCatalog.occasions.forEach { occ ->
                    FilterChip(
                        selected = occasionFilter == occ,
                        onClick = { occasionFilter = if (occasionFilter == occ) null else occ },
                        label = { Text(occ) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredOutfits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EditorialEmptyStateCard(
                        icon = WearlyIcons.AutoAwesome,
                        title = "No Saved Outfits Yet",
                        subtitle = "Combine tops, bottoms, outerwear, shoes, and accessories in the Visual Outfit Creator or explore Rule-Based Suggestions.",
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
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredOutfits, key = { it.outfit.id }) { detailed ->
                        SavedOutfitCard(
                            detailed = detailed,
                            onClick = { outfitBeingInspected = detailed },
                            onToggleFavorite = { onToggleOutfitFavorite(detailed.outfit) },
                            onMarkWorn = { onMarkOutfitWorn(detailed.outfit) },
                            onShareImage = { onShareOutfitImage(detailed) }
                        )
                    }
                }
            }
        } else {
            // Rule-Based Outfit Discovery Tab (Section 6)
            RuleBasedDiscoverySection(
                clothingCount = clothingItems.count { !it.isArchived },
                suggestions = ruleSuggestions,
                selectedOccasion = selectedSuggestionOccasion,
                selectedSeason = selectedSuggestionSeason,
                favoritesOnly = suggestionFavoritesOnly,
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
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("outfit_card_${detailed.outfit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutfitCollagePreview(
                items = detailed.items.map { it.second },
                modifier = Modifier.size(104.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${detailed.outfit.occasion.uppercase()} • ${detailed.outfit.season.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (detailed.outfit.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite Outfit",
                            tint = if (detailed.outfit.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = detailed.outfit.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = detailed.items.joinToString(" • ") { "${it.first.slotRole}: ${it.second.name}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Worn ${detailed.outfit.wearCount}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onShareImage,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share Outfit as Image",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        FilledTonalButton(
                            onClick = onMarkWorn,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Wear Today", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleBasedDiscoverySection(
    clothingCount: Int,
    suggestions: List<RuleBasedOutfitSuggestion>,
    selectedOccasion: String?,
    selectedSeason: String?,
    favoritesOnly: Boolean,
    onUpdateFilters: (String?, String?, Boolean) -> Unit,
    onRegenerate: () -> Unit,
    onSaveSuggestion: (RuleBasedOutfitSuggestion) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedCard(
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TRANSPARENT RULE ENGINE (100% OFFLINE)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Matches color harmony, occasion, season & rotation rules from your own wardrobe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onRegenerate,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("regenerate_suggestions_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Regenerate")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Preset Combination Filters (Casual, Formal, Work, Party, Sports, Seasonal, Favorites, Random)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedOccasion == null && selectedSeason == null && !favoritesOnly,
                onClick = { onUpdateFilters(null, null, false) },
                label = { Text("All / Random Mix") }
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { onUpdateFilters(selectedOccasion, selectedSeason, !favoritesOnly) },
                label = { Text("Favorite Combos") }
            )
            listOf("Casual", "Formal", "Work", "Party", "Sports").forEach { occ ->
                FilterChip(
                    selected = selectedOccasion == occ,
                    onClick = {
                        val nextOcc = if (selectedOccasion == occ) null else occ
                        onUpdateFilters(nextOcc, selectedSeason, favoritesOnly)
                    },
                    label = { Text("$occ Combos") }
                )
            }
            listOf("Spring", "Summer", "Autumn", "Winter").forEach { sea ->
                FilterChip(
                    selected = selectedSeason == sea,
                    onClick = {
                        val nextSea = if (selectedSeason == sea) null else sea
                        onUpdateFilters(selectedOccasion, nextSea, favoritesOnly)
                    },
                    label = { Text("$sea Season") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (clothingCount == 0 || suggestions.isEmpty()) {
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
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(suggestions, key = { it.id }) { suggestion ->
                    OutlinedCard(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${suggestion.occasion.uppercase()} • ${suggestion.season.uppercase()} • ${suggestion.matchScore}% RULE MATCH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = suggestion.title,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }
                                Button(
                                    onClick = { onSaveSuggestion(suggestion) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(WearlyIcons.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Look")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = role.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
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

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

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

    // Ordered list of (ClothingItem, slotRole)
    var selectedCanvasItems by remember {
        mutableStateOf(
            initialOutfit?.items?.map { (link, item) -> item to link.slotRole } ?: emptyList()
        )
    }

    var activeRoleSlotFilter by remember { mutableStateOf("Top") }

    val colorComboSummary = remember(selectedCanvasItems) {
        selectedCanvasItems.map { it.first.color }.distinct().joinToString(" + ")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialOutfit == null) "Visual Outfit Studio" else "Edit '${initialOutfit.outfit.title}'",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual Canvas Preview
                Text(
                    text = "VISUAL OUTFIT CANVAS (${selectedCanvasItems.size} PIECES)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (selectedCanvasItems.isEmpty()) {
                            Text(
                                text = "Select pieces below (Top, Bottom, Outerwear, Shoes, Accessories, Bag) to assemble your outfit canvas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutfitCollagePreview(
                                    items = selectedCanvasItems.map { it.first },
                                    modifier = Modifier.size(96.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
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
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row {
                                                if (index > 0) {
                                                    IconButton(
                                                        onClick = {
                                                            val mutable = selectedCanvasItems.toMutableList()
                                                            val tmp = mutable[index - 1]
                                                            mutable[index - 1] = mutable[index]
                                                            mutable[index] = tmp
                                                            selectedCanvasItems = mutable
                                                        },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", modifier = Modifier.size(16.dp))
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
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        selectedCanvasItems = selectedCanvasItems.filterIndexed { i, _ -> i != index }
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Remove Item", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (colorComboSummary.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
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
                Text("Select Slot to Add From Wardrobe", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.slotRoles.forEach { role ->
                        FilterChip(
                            selected = activeRoleSlotFilter == role,
                            onClick = { activeRoleSlotFilter = role },
                            label = { Text(role) }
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
                        text = "No clothing pieces in your wardrobe yet. Add items in the Wardrobe tab first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        slotMatchingItems.forEach { piece ->
                            val isSelected = selectedCanvasItems.any { it.first.id == piece.id }
                            OutlinedCard(
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .width(104.dp)
                                    .clickable {
                                        selectedCanvasItems = if (isSelected) {
                                            selectedCanvasItems.filterNot { it.first.id == piece.id }
                                        } else {
                                            selectedCanvasItems + (piece to activeRoleSlotFilter)
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    GarmentThumbnailBox(
                                        photoPath = piece.thumbnailPath.ifEmpty { piece.mainPhotoPath },
                                        colorName = piece.color,
                                        category = piece.category,
                                        contentDescription = piece.name,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(68.dp),
                                        cornerRadius = 8.dp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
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

                Text("Occasion", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.occasions.forEach { occ ->
                        FilterChip(
                            selected = occasion == occ,
                            onClick = { occasion = occ },
                            label = { Text(occ) }
                        )
                    }
                }

                Text("Season", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.seasons.forEach { sea ->
                        FilterChip(
                            selected = season == sea,
                            onClick = { season = sea },
                            label = { Text(sea) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Favorite Outfit", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFavorite, onCheckedChange = { isFavorite = it })
                }
            }
        },
        confirmButton = {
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
                modifier = Modifier.testTag("save_outfit_button")
            ) {
                Text("Save Outfit")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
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
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutfitCollagePreview(
                    items = detailed.items.map { it.second },
                    modifier = Modifier.size(110.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${detailed.outfit.occasion.uppercase()} • ${detailed.outfit.season.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = detailed.outfit.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    if (detailed.outfit.colorCombination.isNotBlank()) {
                        Text(
                            text = "Palette: ${detailed.outfit.colorCombination}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onMarkWorn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Worn (${detailed.outfit.wearCount}x)")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onShareImage,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Image")
                }
                OutlinedButton(
                    onClick = onSaveImage,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(WearlyIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Device")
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
            detailed.items.forEach { (link, item) ->
                OutlinedCard(
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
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

            if (collections.isNotEmpty()) {
                Text("Assign to Collections", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    collections.forEach { col ->
                        val inCol = col.outfits.any { it.id == detailed.outfit.id }
                        FilterChip(
                            selected = inCol,
                            onClick = { onToggleInCollection(col.collection.id, inCol) },
                            label = { Text(col.collection.name) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Text("Edit Look")
                }
                OutlinedButton(onClick = onDuplicate, modifier = Modifier.weight(1f)) {
                    Text("Duplicate")
                }
                OutlinedButton(
                    onClick = onDeleteRequest,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Delete")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
