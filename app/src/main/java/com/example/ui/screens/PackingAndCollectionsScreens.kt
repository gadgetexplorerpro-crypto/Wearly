package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TRAVEL WARDROBE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Packing Lists",
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = { showCreateTripDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("create_trip_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Trip", maxLines = 1, softWrap = false)
                }
            }
        }

        // Reusable Templates Strip
        if (templates.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "REUSABLE PACKING TEMPLATES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        templates.forEach { tpl ->
                            LuxuryChip(
                                label = "Reuse: ${tpl.trip.title}",
                                selected = false,
                                leadingIcon = WearlyIcons.ContentCopy,
                                onClick = {
                                    onDuplicateFromTemplate(
                                        tpl,
                                        "${tpl.trip.title} (Trip Copy)",
                                        todayIso,
                                        todayIso
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Trip Selector Tabs
        if (tripsDetailed.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tripsDetailed.forEach { tripDet ->
                        LuxuryChip(
                            label = buildString {
                                append(tripDet.trip.title)
                                if (tripDet.trip.isTemplate) append(" [Template]")
                            },
                            selected = activeTrip?.trip?.id == tripDet.trip.id,
                            onClick = { selectedTripId = tripDet.trip.id }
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
                WearlyElevatedCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
                            IconButton(
                                onClick = { tripPendingDeletion = activeTrip.trip },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customItemInput,
                                onValueChange = { customItemInput = it },
                                placeholder = { Text("Add checklist item...") },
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
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Add", maxLines = 1, softWrap = false)
                            }
                        }

                        OutlinedButton(
                            onClick = { showWardrobePickerForTripId = activeTrip.trip.id },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(WearlyIcons.Checkroom, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add From Wardrobe & Outfits", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            items(activeTrip.packingItems, key = { "pack_${it.id}" }) { item ->
                WearlyElevatedCard(shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onTogglePackingItem(item) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isPacked,
                            onCheckedChange = { onTogglePackingItem(item) }
                        )
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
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
                        IconButton(
                            onClick = { onDeletePackingItem(item) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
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
        Dialog(
            onDismissRequest = { showWardrobePickerForTripId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .heightIn(max = 640.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Add From Wardrobe & Outfits", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                                ) {
                                    Text("+ Pack '${det.outfit.title}' (${det.items.size} pcs)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        Text("Individual Clothing Pieces", style = MaterialTheme.typography.labelLarge)
                        clothingItems.filter { !it.isArchived }.forEach { piece ->
                            OutlinedButton(
                                onClick = {
                                    onAddPackingItem(tripId, "${piece.name} (${piece.color})", piece.category, piece.id, null)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                            ) {
                                Text("+ ${piece.name} (${piece.subcategory})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showWardrobePickerForTripId = null },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Done", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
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
                .heightIn(max = 700.dp)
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
                    Text("Create Travel Packing List", style = MaterialTheme.typography.headlineSmall)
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Trip Type", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.tripTypes.forEach { t ->
                                LuxuryChip(
                                    label = t,
                                    selected = tripType == t,
                                    onClick = { tripType = t }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Expected Weather", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.weatherOptions.forEach { w ->
                                LuxuryChip(
                                    label = w,
                                    selected = expectedWeather == w,
                                    onClick = { expectedWeather = w }
                                )
                            }
                        }
                    }

                    if (outfitsDetailed.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Select Outfits to Pack", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                outfitsDetailed.forEach { det ->
                                    val selected = det.outfit.id in selectedOutfitIds
                                    LuxuryChip(
                                        label = det.outfit.title,
                                        selected = selected,
                                        onClick = {
                                            selectedOutfitIds = if (selected) selectedOutfitIds - det.outfit.id else selectedOutfitIds + det.outfit.id
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (clothingItems.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Select Individual Clothing", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                clothingItems.forEach { piece ->
                                    val selected = piece.id in selectedClothingIds
                                    LuxuryChip(
                                        label = piece.name,
                                        selected = selected,
                                        onClick = {
                                            selectedClothingIds = if (selected) selectedClothingIds - piece.id else selectedClothingIds + piece.id
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Save as Reusable Packing Template", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isTemplate, onCheckedChange = { isTemplate = it })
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
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_trip_btn")
                    ) {
                        Text("Create Trip", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CAPSULES & CURATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Collections",
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("add_collection_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Capsule", maxLines = 1, softWrap = false)
                }
            }
        }

        items(collectionsDetailed, key = { it.collection.id }) { colDet ->
            WearlyElevatedCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = "Share Collection")
                            }
                            IconButton(
                                onClick = { collectionPendingDeletion = colDet.collection },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete Collection")
                            }
                        }
                    }

                    if (colDet.clothingItems.isNotEmpty() || colDet.outfits.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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

                    OutlinedButton(
                        onClick = { managingCollection = colDet },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = "Manage '${colDet.collection.name}'",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Create Wardrobe Collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Collection Name *") },
                        placeholder = { Text("e.g., Autumn Capsule") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WardrobeCatalog.seasons.forEach { s ->
                            LuxuryChip(
                                label = s,
                                selected = season == s,
                                onClick = { season = s }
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
                    },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Save Collection", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCreateDialog = false },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    managingCollection?.let { targetCol ->
        val freshCol = collectionsDetailed.firstOrNull { it.collection.id == targetCol.collection.id } ?: targetCol
        Dialog(
            onDismissRequest = { managingCollection = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .heightIn(max = 640.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Curate '${freshCol.collection.name}'",
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { managingCollection = null },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Done", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

