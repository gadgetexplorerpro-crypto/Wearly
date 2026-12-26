package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ClothingItem
import com.example.data.local.CollectionDetailed
import com.example.data.local.WearHistory
import com.example.data.model.WardrobeCatalog
import com.example.ui.components.*
import com.example.util.ImageStorageManager
import com.example.util.StoredPhotoResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeScreen(
    clothingItems: List<ClothingItem>,
    wearHistory: List<WearHistory>,
    collections: List<CollectionDetailed>,
    currencySymbol: String,
    openAddDialogInitially: Boolean = false,
    onConsumeInitialAddDialog: () -> Unit = {},
    initialInspectItem: ClothingItem? = null,
    onConsumeInitialInspectItem: () -> Unit = {},
    onSaveClothingItem: (ClothingItem) -> Unit,
    onDuplicateClothingItem: (ClothingItem) -> Unit,
    onToggleFavorite: (ClothingItem) -> Unit,
    onToggleArchive: (ClothingItem) -> Unit,
    onDeleteClothingItem: (ClothingItem) -> Unit,
    onMarkItemWorn: (ClothingItem) -> Unit,
    onToggleItemInCollection: (Long, Long, Boolean) -> Unit,
    onImportUriPhoto: suspend (Uri) -> StoredPhotoResult?,
    onImportCameraFile: suspend (File) -> StoredPhotoResult?,
    onShowMessage: (String) -> Unit,
    onNavigateToSubScreen: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }
    var selectedSeason by remember { mutableStateOf<String?>(null) }
    var selectedOccasion by remember { mutableStateOf<String?>(null) }
    var showArchived by remember { mutableStateOf(false) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showNeverWornOnly by remember { mutableStateOf(false) }
    var showMostWornOnly by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(true) }
    var sortOption by remember { mutableStateOf("Newest") }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    var showEditorDialog by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<ClothingItem?>(null) }
    var itemBeingInspected by remember { mutableStateOf<ClothingItem?>(null) }
    var itemPendingDeletion by remember { mutableStateOf<ClothingItem?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(openAddDialogInitially) {
        if (openAddDialogInitially) {
            itemBeingEdited = null
            showEditorDialog = true
            onConsumeInitialAddDialog()
        }
    }

    LaunchedEffect(initialInspectItem) {
        if (initialInspectItem != null) {
            itemBeingInspected = initialInspectItem
            onConsumeInitialInspectItem()
        }
    }

    // Multiple Photo Selection for batch adding multiple clothing items at once
    val batchMultiPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                var addedCount = 0
                uris.forEachIndexed { idx, uri ->
                    val stored = onImportUriPhoto(uri)
                    if (stored != null) {
                        onSaveClothingItem(
                            ClothingItem(
                                name = "Wardrobe Piece #${clothingItems.size + idx + 1}",
                                mainPhotoPath = stored.originalPath,
                                thumbnailPath = stored.thumbnailPath,
                                category = selectedCategory ?: "Tops",
                                subcategory = WardrobeCatalog.categoryToSubcategories[selectedCategory ?: "Tops"]?.firstOrNull() ?: "T-shirts"
                            )
                        )
                        addedCount++
                    }
                }
                if (addedCount > 0) {
                    onShowMessage("Batch-imported $addedCount clothing items from gallery.")
                }
            }
        }
    }

    val filteredAndSortedItems = remember(
        clothingItems,
        searchQuery,
        selectedCategory,
        selectedColor,
        selectedSeason,
        selectedOccasion,
        showArchived,
        showFavoritesOnly,
        showNeverWornOnly,
        showMostWornOnly,
        sortOption
    ) {
        clothingItems
            .filter { it.isArchived == showArchived }
            .filter { !showFavoritesOnly || it.isFavorite }
            .filter { !showNeverWornOnly || it.wearCount == 0 }
            .filter { !showMostWornOnly || it.wearCount >= 3 }
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter { selectedColor == null || it.color.equals(selectedColor, ignoreCase = true) }
            .filter {
                selectedSeason == null ||
                    it.season.equals(selectedSeason, ignoreCase = true) ||
                    it.season == "All Seasons"
            }
            .filter { selectedOccasion == null || it.occasion.equals(selectedOccasion, ignoreCase = true) }
            .filter {
                if (searchQuery.isBlank()) true else {
                    val q = searchQuery.trim().lowercase()
                    it.name.lowercase().contains(q) ||
                        it.brand.lowercase().contains(q) ||
                        it.subcategory.lowercase().contains(q) ||
                        it.color.lowercase().contains(q) ||
                        it.material.lowercase().contains(q) ||
                        it.notes.lowercase().contains(q)
                }
            }
            .let { list ->
                when (sortOption) {
                    "Most Worn" -> list.sortedByDescending { it.wearCount }
                    "Least Worn" -> list.sortedBy { it.wearCount }
                    "Cost Per Wear" -> list.sortedBy { it.costPerWear }
                    "Price: High-Low" -> list.sortedByDescending { it.purchasePrice }
                    "Name A-Z" -> list.sortedBy { it.name.lowercase() }
                    else -> list.sortedByDescending { it.dateAdded }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header: Title "My Wardrobe" on one line with item count as small gray badge.
        // Move Batch Add into "..." menu; keep only one gold "+ Add" button.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (showArchived) "Archived" else "My Wardrobe",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${filteredAndSortedItems.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showMoreMenu = true }
                            .testTag("wardrobe_more_menu_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Wardrobe Actions",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Batch Add Photos", maxLines = 1, softWrap = false) },
                            leadingIcon = {
                                Icon(
                                    imageVector = WearlyIcons.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                batchMultiPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("batch_photo_import_button")
                        )
                        DropdownMenuItem(
                            text = { Text("Collections", maxLines = 1, softWrap = false) },
                            leadingIcon = {
                                Icon(
                                    imageVector = WearlyIcons.CollectionsBookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                onNavigateToSubScreen("COLLECTIONS")
                            },
                            modifier = Modifier.testTag("wardrobe_menu_collections")
                        )
                        DropdownMenuItem(
                            text = { Text("Statistics", maxLines = 1, softWrap = false) },
                            leadingIcon = {
                                Icon(
                                    imageVector = WearlyIcons.Insights,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                onNavigateToSubScreen("STATISTICS")
                            },
                            modifier = Modifier.testTag("wardrobe_menu_statistics")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (showArchived) "Show Active Wardrobe" else "View Archived Pieces",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = WearlyIcons.Checkroom,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                showArchived = !showArchived
                            }
                        )
                    }
                }

                Button(
                    onClick = {
                        itemBeingEdited = null
                        showEditorDialog = true
                    },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("add_clothing_item_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Clothing Item",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search bar full width on its own row
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Search name, brand, fabric, color",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wardrobe_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter chips scroll horizontally + Grid/List and Filter icons as 44dp buttons beside
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LuxuryChip(
                    label = "All Pieces",
                    selected = selectedCategory == null && !showFavoritesOnly && !showArchived && !showNeverWornOnly && !showMostWornOnly,
                    onClick = {
                        selectedCategory = null
                        showFavoritesOnly = false
                        showArchived = false
                        showNeverWornOnly = false
                        showMostWornOnly = false
                    }
                )
                LuxuryChip(
                    label = "Favorites",
                    selected = showFavoritesOnly,
                    leadingIcon = if (showFavoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    onClick = { showFavoritesOnly = !showFavoritesOnly }
                )
                LuxuryChip(
                    label = "Never Worn",
                    selected = showNeverWornOnly,
                    onClick = {
                        showNeverWornOnly = !showNeverWornOnly
                        if (showNeverWornOnly) showMostWornOnly = false
                    }
                )
                LuxuryChip(
                    label = "Most Worn",
                    selected = showMostWornOnly,
                    onClick = {
                        showMostWornOnly = !showMostWornOnly
                        if (showMostWornOnly) {
                            showNeverWornOnly = false
                            sortOption = "Most Worn"
                        }
                    }
                )
                WardrobeCatalog.allCategories.forEach { category ->
                    LuxuryChip(
                        label = category,
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = if (selectedCategory == category) null else category
                        }
                    )
                }
                LuxuryChip(
                    label = "Archived",
                    selected = showArchived,
                    onClick = { showArchived = !showArchived }
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isGridView = !isGridView
                    }
                    .testTag("wardrobe_view_toggle_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isGridView) WearlyIcons.ViewAgenda else WearlyIcons.GridView,
                    contentDescription = if (isGridView) "Switch to List View" else "Switch to Grid View",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showFilterSheet = true }
                    .testTag("wardrobe_filter_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = WearlyIcons.Tune,
                    contentDescription = "Filter and Sort Wardrobe",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Active secondary filter indicators
        if (selectedColor != null || selectedSeason != null || selectedOccasion != null || sortOption != "Newest") {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LuxuryChip(
                    label = "Sort: $sortOption",
                    selected = true,
                    onClick = { showFilterSheet = true }
                )
                selectedColor?.let { c ->
                    LuxuryChip(
                        label = "Color: $c ✕",
                        selected = true,
                        onClick = { selectedColor = null }
                    )
                }
                selectedSeason?.let { s ->
                    LuxuryChip(
                        label = "Season: $s ✕",
                        selected = true,
                        onClick = { selectedSeason = null }
                    )
                }
                selectedOccasion?.let { o ->
                    LuxuryChip(
                        label = "Occasion: $o ✕",
                        selected = true,
                        onClick = { selectedOccasion = null }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                isRefreshing = true
                scope.launch {
                    delay(420)
                    isRefreshing = false
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (filteredAndSortedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 140.dp, top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EditorialEmptyStateCard(
                        icon = WearlyIcons.Checkroom,
                        title = if (clothingItems.isEmpty()) "Start Your Digital Wardrobe" else "No Matching Pieces Found",
                        subtitle = if (clothingItems.isEmpty()) {
                            "Photograph garments with your camera, import from gallery, or create items manually."
                        } else {
                            "Try clearing your active category, color, or search filters."
                        },
                        primaryButtonText = if (clothingItems.isEmpty()) "Add Clothing Item" else "Reset Filters",
                        onPrimaryClick = {
                            if (clothingItems.isEmpty()) {
                                itemBeingEdited = null
                                showEditorDialog = true
                            } else {
                                searchQuery = ""
                                selectedCategory = null
                                selectedColor = null
                                selectedSeason = null
                                selectedOccasion = null
                                showFavoritesOnly = false
                                showArchived = false
                                showNeverWornOnly = false
                                showMostWornOnly = false
                            }
                        },
                        testTag = "wardrobe_empty_state"
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columnCount = when {
                        !isGridView -> 1
                        maxWidth >= 600.dp -> 3
                        else -> 2
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        contentPadding = PaddingValues(bottom = WearlySpacing.navBottomPadding),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("wardrobe_grid")
                    ) {
                        items(filteredAndSortedItems, key = { it.id }) { item ->
                            ClothingGridCard(
                                item = item,
                                currencySymbol = currencySymbol,
                                onClick = { itemBeingInspected = item },
                                onToggleFavorite = { onToggleFavorite(item) },
                                onWearNow = { onMarkItemWorn(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Filter & Sort Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Filter & Sort Wardrobe",
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text("Sort By", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Newest", "Most Worn", "Least Worn", "Cost Per Wear", "Price: High-Low", "Name A-Z").forEach { option ->
                        LuxuryChip(
                            label = option,
                            selected = sortOption == option,
                            onClick = { sortOption = option }
                        )
                    }
                }

                Text("Color Filter", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LuxuryChip(
                        label = "All Colors",
                        selected = selectedColor == null,
                        onClick = { selectedColor = null }
                    )
                    WardrobeCatalog.colors.forEach { colorOption ->
                        ColorSwatchChip(
                            colorName = colorOption.name,
                            selected = selectedColor == colorOption.name,
                            onClick = {
                                selectedColor = if (selectedColor == colorOption.name) null else colorOption.name
                            }
                        )
                    }
                }

                Text("Season Filter", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LuxuryChip(
                        label = "Any Season",
                        selected = selectedSeason == null,
                        onClick = { selectedSeason = null }
                    )
                    WardrobeCatalog.seasons.forEach { season ->
                        LuxuryChip(
                            label = season,
                            selected = selectedSeason == season,
                            onClick = { selectedSeason = if (selectedSeason == season) null else season }
                        )
                    }
                }

                Text("Occasion Filter", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LuxuryChip(
                        label = "Any Occasion",
                        selected = selectedOccasion == null,
                        onClick = { selectedOccasion = null }
                    )
                    WardrobeCatalog.occasions.forEach { occ ->
                        LuxuryChip(
                            label = occ,
                            selected = selectedOccasion == occ,
                            onClick = { selectedOccasion = if (selectedOccasion == occ) null else occ }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            selectedCategory = null
                            selectedColor = null
                            selectedSeason = null
                            selectedOccasion = null
                            showFavoritesOnly = false
                            showArchived = false
                            sortOption = "Newest"
                        }
                    ) {
                        Text("Reset All", maxLines = 1, softWrap = false)
                    }
                    Button(onClick = { showFilterSheet = false }) {
                        Text("Apply Filters", maxLines = 1, softWrap = false)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Add / Edit Clothing Item Full Form Dialog
    if (showEditorDialog) {
        ClothingEditorDialog(
            initialItem = itemBeingEdited,
            currencySymbol = currencySymbol,
            onDismiss = { showEditorDialog = false },
            onSave = { updated ->
                onSaveClothingItem(updated)
                showEditorDialog = false
                if (itemBeingInspected?.id == updated.id) {
                    itemBeingInspected = updated
                }
            },
            onImportUriPhoto = onImportUriPhoto,
            onImportCameraFile = onImportCameraFile,
            onShowMessage = onShowMessage
        )
    }

    // Inspect Item Details Modal
    itemBeingInspected?.let { inspected ->
        val freshItem = clothingItems.firstOrNull { it.id == inspected.id } ?: inspected
        val itemWearLogs = wearHistory.filter { it.clothingItemId == freshItem.id }
        ClothingDetailSheet(
            item = freshItem,
            itemWearLogs = itemWearLogs,
            collections = collections,
            currencySymbol = currencySymbol,
            onDismiss = { itemBeingInspected = null },
            onEdit = {
                itemBeingInspected = null
                itemBeingEdited = freshItem
                showEditorDialog = true
            },
            onDuplicate = {
                onDuplicateClothingItem(freshItem)
                itemBeingInspected = null
            },
            onToggleFavorite = { onToggleFavorite(freshItem) },
            onToggleArchive = {
                onToggleArchive(freshItem)
                itemBeingInspected = null
            },
            onMarkWorn = { onMarkItemWorn(freshItem) },
            onToggleInCollection = { collectionId, inCol ->
                onToggleItemInCollection(collectionId, freshItem.id, inCol)
            },
            onDeleteRequest = {
                itemBeingInspected = null
                itemPendingDeletion = freshItem
            }
        )
    }

    // Deletion Confirmation Dialog
    itemPendingDeletion?.let { toDelete ->
        ConfirmDeletionDialog(
            title = "Delete '${toDelete.name}'?",
            message = "This garment will be permanently removed from your digital wardrobe and any saved outfits.",
            onConfirm = { onDeleteClothingItem(toDelete) },
            onDismiss = { itemPendingDeletion = null }
        )
    }
}

@Composable
private fun ClothingGridCard(
    item: ClothingItem,
    currencySymbol: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onWearNow: () -> Unit
) {
    WearlyElevatedCard(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clothing_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                GarmentThumbnailBox(
                    photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                    colorName = item.color,
                    category = item.category,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp)
                )
                AnimatedFavoriteButton(
                    isFavorite = item.isFavorite,
                    contentDescription = "Favorite ${item.name}",
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildString {
                    append(item.subcategory)
                    append(" • ")
                    append(item.color)
                    if (item.brand.isNotBlank()) append(" • ${item.brand}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.wearCount}x • $currencySymbol${String.format("%.0f", item.costPerWear)}/w",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onWearNow,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 40.dp)
                ) {
                    Text(
                        text = "Wear",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClothingEditorDialog(
    initialItem: ClothingItem?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (ClothingItem) -> Unit,
    onImportUriPhoto: suspend (Uri) -> StoredPhotoResult?,
    onImportCameraFile: suspend (File) -> StoredPhotoResult?,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var mainPhotoPath by remember { mutableStateOf(initialItem?.mainPhotoPath ?: "") }
    var thumbnailPath by remember { mutableStateOf(initialItem?.thumbnailPath ?: "") }
    var additionalPhotos by remember {
        mutableStateOf(initialItem?.additionalPhotoList ?: emptyList())
    }
    var category by remember { mutableStateOf(initialItem?.category ?: "Tops") }
    val subcategoriesForSelected = WardrobeCatalog.categoryToSubcategories[category] ?: listOf("T-shirts")
    var subcategory by remember(category) {
        mutableStateOf(
            if (initialItem?.category == category && initialItem.subcategory in subcategoriesForSelected) {
                initialItem.subcategory
            } else {
                subcategoriesForSelected.first()
            }
        )
    }
    var brand by remember { mutableStateOf(initialItem?.brand ?: "") }
    var size by remember { mutableStateOf(initialItem?.size ?: "") }
    var color by remember { mutableStateOf(initialItem?.color ?: "Black") }
    var secondaryColors by remember { mutableStateOf(initialItem?.secondaryColors ?: "") }
    var pattern by remember { mutableStateOf(initialItem?.pattern ?: "Solid") }
    var material by remember { mutableStateOf(initialItem?.material ?: "Cotton") }
    var season by remember { mutableStateOf(initialItem?.season ?: "All Seasons") }
    var occasion by remember { mutableStateOf(initialItem?.occasion ?: "Casual") }
    var purchasePriceText by remember {
        mutableStateOf(if (initialItem != null && initialItem.purchasePrice > 0.0) initialItem.purchasePrice.toString() else "")
    }
    var purchaseDate by remember { mutableStateOf(initialItem?.purchaseDate ?: "") }
    var purchaseLocation by remember { mutableStateOf(initialItem?.purchaseLocation ?: "") }
    var condition by remember { mutableStateOf(initialItem?.condition ?: "Excellent") }
    var isFavorite by remember { mutableStateOf(initialItem?.isFavorite ?: false) }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = onImportUriPhoto(uri)
                if (stored != null) {
                    mainPhotoPath = stored.originalPath
                    thumbnailPath = stored.thumbnailPath
                }
            }
        }
    }

    val additionalPhotosPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val paths = mutableListOf<String>()
                for (u in uris) {
                    val stored = onImportUriPhoto(u)
                    if (stored != null) paths.add(stored.originalPath)
                }
                additionalPhotos = (additionalPhotos + paths).distinct()
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null) {
            scope.launch {
                val stored = onImportCameraFile(file)
                if (stored != null) {
                    mainPhotoPath = stored.originalPath
                    thumbnailPath = stored.thumbnailPath
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (file, uri) = ImageStorageManager.createTempCameraCaptureUri(context)
            pendingCameraFile = file
            takePictureLauncher.launch(uri)
        } else {
            onShowMessage("Camera permission denied. You can still select photos from Gallery.")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
                .heightIn(max = 720.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialItem == null) "Add Clothing Piece" else "Edit '${initialItem.name}'",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GarmentThumbnailBox(
                            photoPath = thumbnailPath.ifEmpty { mainPhotoPath },
                            colorName = color,
                            category = category,
                            contentDescription = name.ifBlank { "Selected garment preview" },
                            modifier = Modifier.size(84.dp)
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Icon(WearlyIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Camera", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        galleryPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Icon(WearlyIcons.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", maxLines = 1, softWrap = false)
                                }
                            }
                            TextButton(
                                onClick = {
                                    additionalPhotosPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text("+ Extra Photos (${additionalPhotos.size})", maxLines = 1, softWrap = false)
                            }
                        }
                    }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Clothing Name *") },
                    placeholder = { Text("e.g., Tailored Linen Blazer") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clothing_name_input")
                )

                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WardrobeCatalog.allCategories.forEach { cat ->
                        LuxuryChip(
                            label = cat,
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }

                Text("Subcategory", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subcategoriesForSelected.forEach { sub ->
                        LuxuryChip(
                            label = sub,
                            selected = subcategory == sub,
                            onClick = { subcategory = sub }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = { Text("Size") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Primary Color", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WardrobeCatalog.colors.forEach { colOpt ->
                        ColorSwatchChip(
                            colorName = colOpt.name,
                            selected = color == colOpt.name,
                            onClick = { color = colOpt.name }
                        )
                    }
                }

                Text("Season", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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

                Text("Occasion", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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

                var showMoreGarmentDetails by remember { mutableStateOf(initialItem != null) }
                TextButton(
                    onClick = { showMoreGarmentDetails = !showMoreGarmentDetails },
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 0.dp),
                    modifier = Modifier.testTag("toggle_more_garment_details")
                ) {
                    Text(
                        text = if (showMoreGarmentDetails) "Hide Fabric, Price & Care Details" else "+ More Details (Fabric, Price, Notes)",
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (showMoreGarmentDetails) {
                    OutlinedTextField(
                        value = secondaryColors,
                        onValueChange = { secondaryColors = it },
                        label = { Text("Secondary Colors (optional)") },
                        placeholder = { Text("e.g., Ivory, Gold hardware") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Pattern", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WardrobeCatalog.patterns.forEach { pat ->
                            LuxuryChip(
                                label = pat,
                                selected = pattern == pat,
                                onClick = { pattern = pat }
                            )
                        }
                    }

                    Text("Material", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WardrobeCatalog.materials.forEach { mat ->
                            LuxuryChip(
                                label = mat,
                                selected = material == mat,
                                onClick = { material = mat }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = purchasePriceText,
                            onValueChange = { purchasePriceText = it },
                            label = { Text("Price ($currencySymbol)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = purchaseDate,
                            onValueChange = { purchaseDate = it },
                            label = { Text("Purchase Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = purchaseLocation,
                        onValueChange = { purchaseLocation = it },
                        label = { Text("Purchase Location / Store") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Current Condition", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WardrobeCatalog.conditions.forEach { cond ->
                            LuxuryChip(
                                label = cond,
                                selected = condition == cond,
                                onClick = { condition = cond }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark as Favorite Piece", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isFavorite, onCheckedChange = { isFavorite = it })
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Care & Styling Notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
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
                            val trimmedName = name.trim()
                            if (trimmedName.isEmpty()) {
                                onShowMessage("Please enter a clothing name.")
                                return@Button
                            }
                            val parsedPrice = purchasePriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            val item = (initialItem ?: ClothingItem(name = trimmedName, category = category, subcategory = subcategory)).copy(
                                name = trimmedName,
                                mainPhotoPath = mainPhotoPath,
                                thumbnailPath = thumbnailPath.ifEmpty { mainPhotoPath },
                                additionalPhotosCsv = additionalPhotos.joinToString("|"),
                                category = category,
                                subcategory = subcategory,
                                brand = brand.trim(),
                                size = size.trim(),
                                color = color,
                                secondaryColors = secondaryColors.trim(),
                                pattern = pattern,
                                material = material,
                                season = season,
                                occasion = occasion,
                                purchasePrice = parsedPrice,
                                purchaseDate = purchaseDate.trim(),
                                purchaseLocation = purchaseLocation.trim(),
                                condition = condition,
                                isFavorite = isFavorite,
                                notes = notes.trim()
                            )
                            onSave(item)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_clothing_button")
                    ) {
                        Text("Save Piece", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClothingDetailSheet(
    item: ClothingItem,
    itemWearLogs: List<WearHistory>,
    collections: List<CollectionDetailed>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleArchive: () -> Unit,
    onMarkWorn: () -> Unit,
    onToggleInCollection: (Long, Boolean) -> Unit,
    onDeleteRequest: () -> Unit
) {
    var showCollectionsSection by remember { mutableStateOf(false) }
    var showWearLogsSection by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GarmentThumbnailBox(
                    photoPath = item.mainPhotoPath.ifEmpty { item.thumbnailPath },
                    colorName = item.color,
                    category = item.category,
                    contentDescription = item.name,
                    modifier = Modifier.size(104.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.category.uppercase()} • ${item.subcategory.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(item.color)
                            if (item.secondaryColors.isNotBlank()) append(" (${item.secondaryColors})")
                            if (item.brand.isNotBlank()) append(" • ${item.brand}")
                            if (item.size.isNotBlank()) append(" • Size ${item.size}")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onMarkWorn,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark Worn (${item.wearCount}x)",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (item.additionalPhotoList.isNotEmpty()) {
                Text("Additional Photos (${item.additionalPhotoList.size})", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item.additionalPhotoList.forEachIndexed { idx, photoPath ->
                        GarmentThumbnailBox(
                            photoPath = photoPath,
                            colorName = item.color,
                            category = item.category,
                            contentDescription = "${item.name} extra photo ${idx + 1}",
                            modifier = Modifier.size(84.dp),
                            cornerRadius = 12.dp
                        )
                    }
                }
            }

            WearlyElevatedCard(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 1.5.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow("Pattern & Material", "${item.pattern} • ${item.material}")
                    DetailRow("Season & Occasion", "${item.season} • ${item.occasion}")
                    DetailRow("Purchase Price", "$currencySymbol${String.format("%.2f", item.purchasePrice)}")
                    DetailRow("Cost Per Wear", "$currencySymbol${String.format("%.2f", item.costPerWear)} (${item.wearCount} wears)")
                    DetailRow("Last Worn Date", item.lastWornDate ?: "Not worn yet")
                    DetailRow("Condition", item.condition)
                    if (item.purchaseLocation.isNotBlank() || item.purchaseDate.isNotBlank()) {
                        DetailRow("Acquired", "${item.purchaseLocation} ${item.purchaseDate}".trim())
                    }
                    if (item.notes.isNotBlank()) {
                        DetailRow("Notes", item.notes)
                    }
                }
            }

            if (collections.isNotEmpty()) {
                WearlyExpandableSectionCard(
                    title = "Collections",
                    subtitle = "${collections.count { col -> col.clothingItems.any { it.id == item.id } }} assigned",
                    expanded = showCollectionsSection,
                    onToggle = { showCollectionsSection = !showCollectionsSection }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        collections.forEach { colDetailed ->
                            val isInCol = colDetailed.clothingItems.any { it.id == item.id }
                            LuxuryChip(
                                label = colDetailed.collection.name,
                                selected = isInCol,
                                onClick = { onToggleInCollection(colDetailed.collection.id, isInCol) }
                            )
                        }
                    }
                }
            }

            if (itemWearLogs.isNotEmpty()) {
                WearlyExpandableSectionCard(
                    title = "Recent Wear Logs",
                    subtitle = "${itemWearLogs.size} entries",
                    expanded = showWearLogsSection,
                    onToggle = { showWearLogsSection = !showWearLogsSection }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemWearLogs.take(6).forEach { log ->
                            Text(
                                text = "• ${log.dateIso} — ${log.occasion} ${if (log.notes.isNotBlank()) "(${log.notes})" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Piece", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = onDuplicate,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(WearlyIcons.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Duplicate", maxLines = 1, softWrap = false)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleArchive,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (item.isArchived) "Restore" else "Archive",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    OutlinedButton(
                        onClick = onDeleteRequest,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Delete", maxLines = 1, softWrap = false)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
