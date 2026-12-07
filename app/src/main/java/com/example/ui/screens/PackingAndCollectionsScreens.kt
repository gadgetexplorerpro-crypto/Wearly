package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.local.Collection
import com.example.data.model.WardrobeCatalog
import com.example.ui.components.*

// =========================================================================
// SECTION 11: PACKING LIST AND TRAVEL WARDROBE
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackingScreen(
    tripsDetailed: List<TripDetailed>,
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    todayIso: String,
    onCreateTrip: (Trip, List<Long>, List<Long>) -> Unit,
    onDuplicateFromTemplate: (TripDetailed, String, String, String) -> Unit,
    onAddPackingItem: (Long, String, String, Long?, Long?) -> Unit,
    onTogglePackingItem: (PackingItem) -> Unit,
    onDeletePackingItem: (PackingItem) -> Unit,
    onDeleteTrip: (Trip) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showCreateTripDialog by remember { mutableStateOf(false) }
    var selectedTripId by remember(tripsDetailed) {
        mutableStateOf(tripsDetailed.firstOrNull()?.trip?.id)
    }
    var customItemInput by remember { mutableStateOf("") }
    var showWardrobePickerForTripId by remember { mutableStateOf<Long?>(null) }
    var tripPendingDeletion by remember { mutableStateOf<Trip?>(null) }

    val activeTrip = remember(tripsDetailed, selectedTripId) {
        tripsDetailed.firstOrNull { it.trip.id == selectedTripId } ?: tripsDetailed.firstOrNull()
    }

    val templates = remember(tripsDetailed) {
        tripsDetailed.filter { it.trip.isTemplate }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("packing_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = "TRAVEL WARDROBE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Packing List & Trips",
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
                Button(
                    onClick = { showCreateTripDialog = true },
                    modifier = Modifier.testTag("create_trip_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Trip")
                }
            }
        }

        // Reusable Templates Strip
        if (templates.isNotEmpty()) {
            item {
                Text(
                    text = "REUSABLE PACKING TEMPLATES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { tpl ->
                        AssistChip(
                            onClick = {
                                onDuplicateFromTemplate(
                                    tpl,
                                    "${tpl.trip.title} (Trip Copy)",
                                    todayIso,
                                    todayIso
                                )
                            },
                            leadingIcon = {
                                Icon(WearlyIcons.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Reuse: ${tpl.trip.title}") }
                        )
                    }
                }
            }
        }

        // Trip Selector Tabs
        if (tripsDetailed.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tripsDetailed.forEach { tripDet ->
                        FilterChip(
                            selected = activeTrip?.trip?.id == tripDet.trip.id,
                            onClick = { selectedTripId = tripDet.trip.id },
                            label = {
                                Text(
                                    buildString {
                                        append(tripDet.trip.title)
                                        if (tripDet.trip.isTemplate) append(" [Template]")
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        if (activeTrip == null) {
            item {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.Luggage,
                    title = "No Travel Packing Lists Yet",
                    subtitle = "Create a trip with destination, dates, trip type, and expected weather, then add outfits and clothing from your wardrobe.",
                    primaryButtonText = "Create First Trip",
                    onPrimaryClick = { showCreateTripDialog = true },
                    testTag = "packing_empty_state"
                )
            }
        } else {
            val packedCount = activeTrip.packingItems.count { it.isPacked }
            val totalCount = activeTrip.packingItems.size
            val unpackedCount = totalCount - packedCount

            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeTrip.trip.tripType.uppercase()} • ${activeTrip.trip.expectedWeather.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${activeTrip.trip.title} — ${activeTrip.trip.destination}",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "${activeTrip.trip.departureDate} → ${activeTrip.trip.returnDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { tripPendingDeletion = activeTrip.trip }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete Trip")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Packed: $packedCount / $totalCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Unpacked: $unpackedCount remaining",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val progress = if (totalCount > 0) packedCount.toFloat() / totalCount.toFloat() else 0f
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customItemInput,
                                onValueChange = { customItemInput = it },
                                placeholder = { Text("Add checklist item (e.g., Passport, Charger)...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    if (customItemInput.isNotBlank()) {
                                        onAddPackingItem(
                                            activeTrip.trip.id,
                                            customItemInput.trim(),
                                            "Essentials",
                                            null,
                                            null
                                        )
                                        customItemInput = ""
                                    }
                                }
                            ) {
                                Text("Add")
                            }
                        }

                        OutlinedButton(
                            onClick = { showWardrobePickerForTripId = activeTrip.trip.id },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(WearlyIcons.Checkroom, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Outfits or Clothing From Wardrobe")
                        }
                    }
                }
            }

            items(activeTrip.packingItems, key = { "pack_${it.id}" }) { item ->
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTogglePackingItem(item) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isPacked,
                            onCheckedChange = { onTogglePackingItem(item) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (item.isPacked) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "${item.category} • ${if (item.isPacked) "Packed" else "Unpacked"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeletePackingItem(item) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Item", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showCreateTripDialog) {
        CreateTripDialog(
            clothingItems = clothingItems.filter { !it.isArchived },
            outfitsDetailed = outfitsDetailed,
            todayIso = todayIso,
            onDismiss = { showCreateTripDialog = false },
            onSave = { trip, outfitIds, clothingIds ->
                onCreateTrip(trip, outfitIds, clothingIds)
                showCreateTripDialog = false
            }
        )
    }

    tripPendingDeletion?.let { tripToDelete ->
        ConfirmDeletionDialog(
            title = "Delete Trip '${tripToDelete.title}'?",
            message = "This travel itinerary and its packing checklist will be permanently removed.",
            onConfirm = { onDeleteTrip(tripToDelete) },
            onDismiss = { tripPendingDeletion = null }
        )
    }

    showWardrobePickerForTripId?.let { tripId ->
        AlertDialog(
            onDismissRequest = { showWardrobePickerForTripId = null },
            title = { Text("Add From Wardrobe & Outfits") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (outfitsDetailed.isNotEmpty()) {
                        Text("Saved Outfits", style = MaterialTheme.typography.labelLarge)
                        outfitsDetailed.forEach { det ->
                            OutlinedButton(
                                onClick = {
                                    onAddPackingItem(tripId, "Outfit: ${det.outfit.title}", "Outfits", null, det.outfit.id)
                                    det.items.forEach { (_, piece) ->
                                        onAddPackingItem(tripId, "${piece.name} (${piece.color})", piece.category, piece.id, null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("+ Pack '${det.outfit.title}' (${det.items.size} pcs)")
                            }
                        }
                    }
                    Text("Individual Clothing Pieces", style = MaterialTheme.typography.labelLarge)
                    clothingItems.filter { !it.isArchived }.forEach { piece ->
                        OutlinedButton(
                            onClick = {
                                onAddPackingItem(tripId, "${piece.name} (${piece.color})", piece.category, piece.id, null)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+ ${piece.name} (${piece.subcategory})")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showWardrobePickerForTripId = null }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun CreateTripDialog(
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    todayIso: String,
    onDismiss: () -> Unit,
    onSave: (Trip, List<Long>, List<Long>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var departureDate by remember { mutableStateOf(todayIso) }
    var returnDate by remember { mutableStateOf(todayIso) }
    var tripType by remember { mutableStateOf(WardrobeCatalog.tripTypes.first()) }
    var expectedWeather by remember { mutableStateOf(WardrobeCatalog.weatherOptions.first()) }
    var isTemplate by remember { mutableStateOf(false) }
    var selectedOutfitIds by remember { mutableStateOf(setOf<Long>()) }
    var selectedClothingIds by remember { mutableStateOf(setOf<Long>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Travel Packing List") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Trip Title *") },
                    placeholder = { Text("e.g., Milan Fashion Week") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trip_title_input")
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination *") },
                    placeholder = { Text("e.g., Milan, Italy") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trip_destination_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = departureDate,
                        onValueChange = { departureDate = it },
                        label = { Text("Departure") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = returnDate,
                        onValueChange = { returnDate = it },
                        label = { Text("Return") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Trip Type", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.tripTypes.forEach { t ->
                        FilterChip(
                            selected = tripType == t,
                            onClick = { tripType = t },
                            label = { Text(t) }
                        )
                    }
                }

                Text("Expected Weather (Manual Selection)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardrobeCatalog.weatherOptions.forEach { w ->
                        FilterChip(
                            selected = expectedWeather == w,
                            onClick = { expectedWeather = w },
                            label = { Text(w) }
                        )
                    }
                }

                if (outfitsDetailed.isNotEmpty()) {
                    Text("Select Outfits to Pack", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        outfitsDetailed.forEach { det ->
                            val selected = det.outfit.id in selectedOutfitIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedOutfitIds = if (selected) selectedOutfitIds - det.outfit.id else selectedOutfitIds + det.outfit.id
                                },
                                label = { Text(det.outfit.title) }
                            )
                        }
                    }
                }

                if (clothingItems.isNotEmpty()) {
                    Text("Select Individual Clothing", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        clothingItems.forEach { piece ->
                            val selected = piece.id in selectedClothingIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedClothingIds = if (selected) selectedClothingIds - piece.id else selectedClothingIds + piece.id
                                },
                                label = { Text(piece.name) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Save as Reusable Packing Template", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isTemplate, onCheckedChange = { isTemplate = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || destination.isBlank()) return@Button
                    onSave(
                        Trip(
                            title = title.trim(),
                            destination = destination.trim(),
                            departureDate = departureDate.trim(),
                            returnDate = returnDate.trim(),
                            tripType = tripType,
                            expectedWeather = expectedWeather,
                            isTemplate = isTemplate
                        ),
                        selectedOutfitIds.toList(),
                        selectedClothingIds.toList()
                    )
                },
                modifier = Modifier.testTag("save_trip_btn")
            ) {
                Text("Create Trip")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// =========================================================================
// SECTION 12: WARDROBE COLLECTIONS
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(
    collectionsDetailed: List<CollectionDetailed>,
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    onSaveCollection: (Collection) -> Unit,
    onDeleteCollection: (Collection) -> Unit,
    onToggleClothingInCollection: (Long, Long, Boolean) -> Unit,
    onToggleOutfitInCollection: (Long, Long, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var managingCollection by remember { mutableStateOf<CollectionDetailed?>(null) }
    var collectionPendingDeletion by remember { mutableStateOf<Collection?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("collections_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = "CAPSULES & CURATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Wardrobe Collections",
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("add_collection_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Capsule")
                }
            }
        }

        items(collectionsDetailed, key = { it.collection.id }) { colDet ->
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${colDet.collection.seasonTag.uppercase()} • ${colDet.clothingItems.size} PIECES • ${colDet.outfits.size} OUTFITS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = colDet.collection.name,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            if (colDet.collection.description.isNotBlank()) {
                                Text(
                                    text = colDet.collection.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    val summary = buildString {
                                        appendLine("Wearly Collection: ${colDet.collection.name}")
                                        appendLine(colDet.collection.description)
                                        appendLine("Clothing (${colDet.clothingItems.size}): ${colDet.clothingItems.joinToString { it.name }}")
                                        appendLine("Outfits (${colDet.outfits.size}): ${colDet.outfits.joinToString { it.title }}")
                                    }
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, summary)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Collection"))
                                }
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = "Share Collection")
                            }
                            IconButton(onClick = { collectionPendingDeletion = colDet.collection }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete Collection")
                            }
                        }
                    }

                    if (colDet.clothingItems.isNotEmpty() || colDet.outfits.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            colDet.clothingItems.forEach { piece ->
                                GarmentThumbnailBox(
                                    photoPath = piece.thumbnailPath.ifEmpty { piece.mainPhotoPath },
                                    colorName = piece.color,
                                    category = piece.category,
                                    contentDescription = piece.name,
                                    modifier = Modifier.size(64.dp),
                                    cornerRadius = 10.dp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { managingCollection = colDet },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manage Clothing & Outfits in '${colDet.collection.name}'")
                    }
                }
            }
        }
    }

    collectionPendingDeletion?.let { colToDelete ->
        ConfirmDeletionDialog(
            title = "Delete Collection '${colToDelete.name}'?",
            message = "This capsule collection will be removed. Your clothing pieces and outfits will remain safe in your wardrobe.",
            onConfirm = { onDeleteCollection(colToDelete) },
            onDismiss = { collectionPendingDeletion = null }
        )
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var season by remember { mutableStateOf("All Seasons") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Wardrobe Collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Collection Name *") },
                        placeholder = { Text("e.g., Autumn Capsule") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WardrobeCatalog.seasons.forEach { s ->
                            FilterChip(
                                selected = season == s,
                                onClick = { season = s },
                                label = { Text(s) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        onSaveCollection(
                            Collection(
                                name = name.trim(),
                                description = desc.trim(),
                                seasonTag = season
                            )
                        )
                        showCreateDialog = false
                    }
                ) {
                    Text("Save Collection")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    managingCollection?.let { targetCol ->
        val freshCol = collectionsDetailed.firstOrNull { it.collection.id == targetCol.collection.id } ?: targetCol
        AlertDialog(
            onDismissRequest = { managingCollection = null },
            title = { Text("Curate '${freshCol.collection.name}'") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Clothing Items", style = MaterialTheme.typography.titleSmall)
                    if (clothingItems.isEmpty()) {
                        Text("No clothing items in wardrobe yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        clothingItems.filter { !it.isArchived }.forEach { piece ->
                            val inCol = freshCol.clothingItems.any { it.id == piece.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onToggleClothingInCollection(freshCol.collection.id, piece.id, inCol)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = inCol,
                                    onCheckedChange = {
                                        onToggleClothingInCollection(freshCol.collection.id, piece.id, inCol)
                                    }
                                )
                                Text("${piece.name} (${piece.color})", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Saved Outfits", style = MaterialTheme.typography.titleSmall)
                    if (outfitsDetailed.isEmpty()) {
                        Text("No saved outfits yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        outfitsDetailed.forEach { det ->
                            val inCol = freshCol.outfits.any { it.id == det.outfit.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onToggleOutfitInCollection(freshCol.collection.id, det.outfit.id, inCol)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = inCol,
                                    onCheckedChange = {
                                        onToggleOutfitInCollection(freshCol.collection.id, det.outfit.id, inCol)
                                    }
                                )
                                Text(det.outfit.title, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { managingCollection = null }) {
                    Text("Done")
                }
            }
        )
    }
}
