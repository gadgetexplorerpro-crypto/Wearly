package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ClothingItem
import com.example.data.local.CollectionDetailed
import com.example.data.local.WearHistory
import com.example.data.model.WardrobeCatalog
import com.example.ui.components.*
import com.example.util.ImageStorageManager
import com.example.util.StoredPhotoResult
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
    onShowMessage: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }
    var selectedSeason by remember { mutableStateOf<String?>(null) }
    var selectedOccasion by remember { mutableStateOf<String?>(null) }
    var showArchived by remember { mutableStateOf(false) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf("Newest") }
    var showFilterSheet by remember { mutableStateOf(false) }

    var showEditorDialog by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<ClothingItem?>(null) }
    var itemBeingInspected by remember { mutableStateOf<ClothingItem?>(null) }
    var itemPendingDeletion by remember { mutableStateOf<ClothingItem?>(null) }

    val context = LocalContext.current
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
        sortOption
    ) {
        clothingItems
            .filter { it.isArchived == showArchived }
            .filter { !showFavoritesOnly || it.isFavorite }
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
                    text = "DIGITAL CLOSET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (showArchived) "Archived Wardrobe" else "My Wardrobe (${filteredAndSortedItems.size})",
                    style = MaterialTheme.typography.displaySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        batchMultiPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("batch_photo_import_button")
                ) {
                    Icon(
                        imageVector = WearlyIcons.PhotoLibrary,
                        contentDescription = "Batch Add Multiple Photos",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Batch Add")
                }

                Button(
                    onClick = {
                        itemBeingEdited = null
                        showEditorDialog = true
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_clothing_item_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Clothing Item",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Item")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search and Filter Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name, brand, fabric, color...") },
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
                    .weight(1f)
                    .testTag("wardrobe_search_input")
            )

            FilledTonalIconButton(
                onClick = { showFilterSheet = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("wardrobe_filter_button")
            ) {
                Icon(
                    imageVector = WearlyIcons.Tune,
                    contentDescription = "Filter and Sort Wardrobe"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null && !showFavoritesOnly && !showArchived,
                onClick = {
                    selectedCategory = null
                    showFavoritesOnly = false
                    showArchived = false
                },
                label = { Text("All Pieces") }
            )
            FilterChip(
                selected = showFavoritesOnly,
                onClick = { showFavoritesOnly = !showFavoritesOnly },
                leadingIcon = {
                    Icon(
                        imageVector = if (showFavoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Favorites") }
            )
            WardrobeCatalog.allCategories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category) }
                )
            }
            FilterChip(
                selected = showArchived,
                onClick = { showArchived = !showArchived },
                label = { Text("Archived") }
            )
        }

        // Active secondary filter indicators
        if (selectedColor != null || selectedSeason != null || selectedOccasion != null || sortOption != "Newest") {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort: $sortOption",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                selectedColor?.let { c ->
                    InputChip(
                        selected = true,
                        onClick = { selectedColor = null },
                        label = { Text("Color: $c ✕") }
                    )
                }
                selectedSeason?.let { s ->
                    InputChip(
                        selected = true,
                        onClick = { selectedSeason = null },
                        label = { Text("Season: $s ✕") }
                    )
                }
                selectedOccasion?.let { o ->
                    InputChip(
                        selected = true,
                        onClick = { selectedOccasion = null },
                        label = { Text("Occasion: $o ✕") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredAndSortedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 88.dp),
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
                        }
                    },
                    testTag = "wardrobe_empty_state"
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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

    // Filter & Sort Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false }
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
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("Sort By", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Newest", "Most Worn", "Least Worn", "Cost Per Wear", "Price: High-Low", "Name A-Z").forEach { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { sortOption = option },
                            label = { Text(option) }
                        )
                    }
                }

                Text("Color Filter", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedColor == null,
                        onClick = { selectedColor = null },
                        label = { Text("All Colors") }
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
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSeason == null,
                        onClick = { selectedSeason = null },
                        label = { Text("Any Season") }
                    )
                    WardrobeCatalog.seasons.forEach { season ->
                        FilterChip(
                            selected = selectedSeason == season,
                            onClick = { selectedSeason = if (selectedSeason == season) null else season },
                            label = { Text(season) }
                        )
                    }
                }

                Text("Occasion Filter", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedOccasion == null,
                        onClick = { selectedOccasion = null },
                        label = { Text("Any Occasion") }
                    )
                    WardrobeCatalog.occasions.forEach { occ ->
                        FilterChip(
                            selected = selectedOccasion == occ,
                            onClick = { selectedOccasion = if (selectedOccasion == occ) null else occ },
                            label = { Text(occ) }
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
                        Text("Reset All")
                    }
                    Button(onClick = { showFilterSheet = false }) {
                        Text("Apply Filters")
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
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("clothing_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                GarmentThumbnailBox(
                    photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                    colorName = item.color,
                    category = item.category,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite ${item.name}",
                        tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.subcategory.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(item.color)
                    if (item.brand.isNotBlank()) append(" • ${item.brand}")
                    if (item.size.isNotBlank()) append(" (${item.size})")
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
                    text = "Worn ${item.wearCount}x • $currencySymbol${String.format("%.1f", item.costPerWear)}/w",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onWearNow,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Wear", style = MaterialTheme.typography.labelMedium)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) "Add Clothing Piece" else "Edit '${initialItem.name}'",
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
                // Photo section: Camera, Gallery, Additional Photos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GarmentThumbnailBox(
                        photoPath = thumbnailPath.ifEmpty { mainPhotoPath },
                        colorName = color,
                        category = category,
                        contentDescription = name.ifBlank { "Selected garment preview" },
                        modifier = Modifier.size(84.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(WearlyIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Camera")
                            }
                            OutlinedButton(
                                onClick = {
                                    galleryPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(WearlyIcons.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gallery")
                            }
                        }
                        TextButton(
                            onClick = {
                                additionalPhotosPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("+ Add Extra Photos (${additionalPhotos.size})")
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

                // Category selection
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.allCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                // Subcategory selection
                Text("Subcategory", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subcategoriesForSelected.forEach { sub ->
                        FilterChip(
                            selected = subcategory == sub,
                            onClick = { subcategory = sub },
                            label = { Text(sub) }
                        )
                    }
                }

                // Brand & Size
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

                // Primary Color Swatches
                Text("Primary Color", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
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

                OutlinedTextField(
                    value = secondaryColors,
                    onValueChange = { secondaryColors = it },
                    label = { Text("Secondary Colors (optional)") },
                    placeholder = { Text("e.g., Ivory, Gold hardware") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Pattern & Material
                Text("Pattern", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.patterns.forEach { pat ->
                        FilterChip(
                            selected = pattern == pat,
                            onClick = { pattern = pat },
                            label = { Text(pat) }
                        )
                    }
                }

                Text("Material", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.materials.forEach { mat ->
                        FilterChip(
                            selected = material == mat,
                            onClick = { material = mat },
                            label = { Text(mat) }
                        )
                    }
                }

                // Season & Occasion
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

                // Purchase Details & Condition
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
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.conditions.forEach { cond ->
                        FilterChip(
                            selected = condition == cond,
                            onClick = { condition = cond },
                            label = { Text(cond) }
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
        },
        confirmButton = {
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
                modifier = Modifier.testTag("save_clothing_button")
            ) {
                Text("Save Piece")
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
                GarmentThumbnailBox(
                    photoPath = item.mainPhotoPath.ifEmpty { item.thumbnailPath },
                    colorName = item.color,
                    category = item.category,
                    contentDescription = item.name,
                    modifier = Modifier.size(110.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.category.uppercase()} • ${item.subcategory.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = buildString {
                            append(item.color)
                            if (item.secondaryColors.isNotBlank()) append(" (${item.secondaryColors})")
                            if (item.brand.isNotBlank()) append(" • ${item.brand}")
                            if (item.size.isNotBlank()) append(" • Size ${item.size}")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onMarkWorn,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mark Worn Today (${item.wearCount}x)")
                    }
                }
            }

            if (item.additionalPhotoList.isNotEmpty()) {
                Text("Additional Photos (${item.additionalPhotoList.size})", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item.additionalPhotoList.forEachIndexed { idx, photoPath ->
                        GarmentThumbnailBox(
                            photoPath = photoPath,
                            colorName = item.color,
                            category = item.category,
                            contentDescription = "${item.name} extra photo ${idx + 1}",
                            modifier = Modifier.size(84.dp),
                            cornerRadius = 10.dp
                        )
                    }
                }
            }

            // Metadata grid
            OutlinedCard(
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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

            // Assign to Collections
            if (collections.isNotEmpty()) {
                Text("Collections", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    collections.forEach { colDetailed ->
                        val isInCol = colDetailed.clothingItems.any { it.id == item.id }
                        FilterChip(
                            selected = isInCol,
                            onClick = { onToggleInCollection(colDetailed.collection.id, isInCol) },
                            label = { Text(colDetailed.collection.name) }
                        )
                    }
                }
            }

            // Wear history for this item
            if (itemWearLogs.isNotEmpty()) {
                Text("Recent Wear Logs (${itemWearLogs.size})", style = MaterialTheme.typography.titleMedium)
                itemWearLogs.take(4).forEach { log ->
                    Text(
                        text = "• ${log.dateIso} — ${log.occasion} ${if (log.notes.isNotBlank()) "(${log.notes})" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Buttons (2x2 clean grid so text never clips on compact screens)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Piece")
                }
                OutlinedButton(onClick = onDuplicate, modifier = Modifier.weight(1f)) {
                    Icon(WearlyIcons.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Duplicate")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onToggleArchive, modifier = Modifier.weight(1f)) {
                    Text(if (item.isArchived) "Restore from Archive" else "Archive Piece")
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

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
