package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.*
import com.example.ui.components.LuxuryChip
import com.example.ui.components.WearlyElevatedCard

@Composable
fun GlobalSearchDialog(
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    collectionsDetailed: List<CollectionDetailed>,
    wishlistItems: List<WishlistItem>,
    schedules: List<OutfitSchedule>,
    onDismiss: () -> Unit,
    onSelectClothingItem: (ClothingItem) -> Unit,
    onNavigateToSection: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var scopeFilter by remember { mutableStateOf("All") }

    val q = query.trim().lowercase()

    val matchingClothing = remember(clothingItems, q, scopeFilter) {
        if (scopeFilter !in listOf("All", "Clothing", "Brands")) emptyList()
        else clothingItems.filter { item ->
            q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.brand.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.subcategory.lowercase().contains(q) ||
                item.color.lowercase().contains(q)
        }
    }

    val matchingOutfits = remember(outfitsDetailed, q, scopeFilter) {
        if (scopeFilter !in listOf("All", "Outfits")) emptyList()
        else outfitsDetailed.filter { det ->
            q.isEmpty() ||
                det.outfit.title.lowercase().contains(q) ||
                det.outfit.occasion.lowercase().contains(q) ||
                det.outfit.season.lowercase().contains(q) ||
                det.items.any { it.second.name.lowercase().contains(q) }
        }
    }

    val matchingCollections = remember(collectionsDetailed, q, scopeFilter) {
        if (scopeFilter !in listOf("All", "Collections")) emptyList()
        else collectionsDetailed.filter { col ->
            q.isEmpty() ||
                col.collection.name.lowercase().contains(q) ||
                col.collection.description.lowercase().contains(q)
        }
    }

    val matchingWishlist = remember(wishlistItems, q, scopeFilter) {
        if (scopeFilter !in listOf("All", "Wishlist", "Brands")) emptyList()
        else wishlistItems.filter { wish ->
            q.isEmpty() ||
                wish.name.lowercase().contains(q) ||
                wish.brand.lowercase().contains(q) ||
                wish.storeName.lowercase().contains(q)
        }
    }

    val matchingSchedules = remember(schedules, outfitsDetailed, q, scopeFilter) {
        if (scopeFilter !in listOf("All", "Calendar")) emptyList()
        else {
            val outfitMap = outfitsDetailed.associateBy { it.outfit.id }
            schedules.filter { sched ->
                val title = outfitMap[sched.outfitId]?.outfit?.title.orEmpty()
                q.isEmpty() ||
                    sched.dateIso.contains(q) ||
                    sched.occasionLabel.lowercase().contains(q) ||
                    title.lowercase().contains(q)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(min = 380.dp, max = 660.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Global Search",
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Search")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search clothing, outfits, brands, wishlist...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Clothing", "Outfits", "Brands", "Collections", "Wishlist", "Calendar").forEach { tab ->
                        LuxuryChip(
                            label = tab,
                            selected = scopeFilter == tab,
                            onClick = { scopeFilter = tab }
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    if (matchingClothing.isNotEmpty()) {
                        item {
                            Text("CLOTHING & BRANDS (${matchingClothing.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(matchingClothing.take(8), key = { "gs_c_${it.id}" }) { item ->
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                onClick = {
                                    onDismiss()
                                    onSelectClothingItem(item)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${item.category} • ${item.subcategory} • ${item.color} ${if (item.brand.isNotBlank()) "• ${item.brand}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (matchingOutfits.isNotEmpty()) {
                        item {
                            Text("OUTFITS (${matchingOutfits.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(matchingOutfits.take(6), key = { "gs_o_${it.outfit.id}" }) { det ->
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                onClick = {
                                    onDismiss()
                                    onNavigateToSection("OUTFITS")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(det.outfit.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${det.outfit.occasion} • ${det.outfit.season} (${det.items.size} pieces)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (matchingCollections.isNotEmpty()) {
                        item {
                            Text("COLLECTIONS (${matchingCollections.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(matchingCollections.take(5), key = { "gs_col_${it.collection.id}" }) { col ->
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                onClick = {
                                    onDismiss()
                                    onNavigateToSection("COLLECTIONS")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(col.collection.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${col.clothingItems.size} items • ${col.outfits.size} outfits",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (matchingWishlist.isNotEmpty()) {
                        item {
                            Text("WISHLIST (${matchingWishlist.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(matchingWishlist.take(5), key = { "gs_w_${it.id}" }) { wish ->
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                onClick = {
                                    onDismiss()
                                    onNavigateToSection("WISHLIST")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(wish.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${wish.priority} Priority • ${wish.brand}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (matchingSchedules.isNotEmpty()) {
                        item {
                            Text("CALENDAR PLANS (${matchingSchedules.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(matchingSchedules.take(5), key = { "gs_s_${it.id}" }) { sched ->
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                onClick = {
                                    onDismiss()
                                    onNavigateToSection("CALENDAR")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Planned on ${sched.dateIso}", style = MaterialTheme.typography.titleSmall)
                                    if (sched.occasionLabel.isNotBlank()) {
                                        Text(
                                            sched.occasionLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (
                        matchingClothing.isEmpty() &&
                        matchingOutfits.isEmpty() &&
                        matchingCollections.isEmpty() &&
                        matchingWishlist.isEmpty() &&
                        matchingSchedules.isEmpty()
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (q.isBlank()) "No records yet in this section." else "No matches found for \"$query\"",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Try another keyword or switch search scope above.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
