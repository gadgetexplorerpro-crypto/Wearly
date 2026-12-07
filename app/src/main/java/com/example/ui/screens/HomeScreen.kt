package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.ui.components.*
import com.example.viewmodel.WardrobeStatistics
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile,
    appPreferences: AppPreferences,
    clothingItems: List<ClothingItem>,
    outfitsDetailed: List<OutfitDetailed>,
    schedules: List<OutfitSchedule>,
    wearHistory: List<WearHistory>,
    statistics: WardrobeStatistics,
    todayIso: String,
    onQuickAddClothing: () -> Unit,
    onQuickCreateOutfit: () -> Unit,
    onNavigateToWardrobe: () -> Unit,
    onNavigateToOutfits: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToSubScreen: (String) -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onMarkOutfitWornToday: (Outfit) -> Unit,
    onClothingItemClick: (ClothingItem) -> Unit
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val activeItems = remember(clothingItems) { clothingItems.filter { !it.isArchived } }
    val todaySchedule = remember(schedules, todayIso) {
        schedules.firstOrNull { it.dateIso == todayIso }
    }
    val todayOutfit = remember(todaySchedule, outfitsDetailed, wearHistory, todayIso) {
        val scheduledOutfit = todaySchedule?.let { sched ->
            outfitsDetailed.firstOrNull { it.outfit.id == sched.outfitId }
        }
        if (scheduledOutfit != null) {
            scheduledOutfit
        } else {
            val wornTodayId = wearHistory.firstOrNull { it.dateIso == todayIso && it.outfitId != null }?.outfitId
            wornTodayId?.let { id -> outfitsDetailed.firstOrNull { it.outfit.id == id } }
        }
    }

    val upcomingPlans = remember(schedules, outfitsDetailed, todayIso) {
        val outfitById = outfitsDetailed.associateBy { it.outfit.id }
        schedules
            .filter { it.dateIso >= todayIso }
            .sortedBy { it.dateIso }
            .take(5)
            .mapNotNull { sched ->
                outfitById[sched.outfitId]?.let { sched to it }
            }
    }

    val recentlyAdded = remember(activeItems) { activeItems.take(8) }
    val recentlyWornHistory = remember(wearHistory) { wearHistory.take(6) }
    val favoriteClothing = remember(activeItems) { activeItems.filter { it.isFavorite }.take(8) }
    val favoriteOutfits = remember(outfitsDetailed) { outfitsDetailed.filter { it.outfit.isFavorite }.take(6) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Editorial Masthead & Greeting
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WEARLY • DIGITAL ATELIER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val nameSuffix = if (userProfile.displayName.isNotBlank()) ", ${userProfile.displayName}" else ""
                    Text(
                        text = "$greeting$nameSuffix",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your Wardrobe. Your Style. Your Everyday.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("global_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search Wardrobe, Outfits, Brands & Plans",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 2. Hero Editorial Banner with Quick Actions
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_editorial_wardrobe_hero_1796455281219),
                        contentDescription = "Wearly Fashion Editorial Wardrobe Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x331C1917),
                                        Color(0xCC1C1917)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC1C1917),
                            border = BorderStroke(1.dp, Color(0x55FFFFFF))
                        ) {
                            Text(
                                text = if (appPreferences.isWearlyProSubscribed) "WEARLY PRO ATELIER" else "OFFLINE DIGITAL CLOSET",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF4F0EA),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Curate & Plan effortlessly",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onQuickAddClothing,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFAF8F5),
                                        contentColor = Color(0xFF1C1917)
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_quick_add_clothing_button")
                                ) {
                                    Icon(
                                        imageVector = WearlyIcons.AddAPhoto,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Clothing")
                                }
                                OutlinedButton(
                                    onClick = onQuickCreateOutfit,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_create_outfit_shortcut")
                                ) {
                                    Icon(
                                        imageVector = WearlyIcons.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Outfit")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Studio Quick Feature Navigation Strip (Analytics, Wishlist, Travel Packing, Collections)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureQuickPill(
                    icon = WearlyIcons.Insights,
                    label = "Statistics",
                    onClick = { onNavigateToSubScreen("STATISTICS") },
                    testTag = "quick_nav_statistics",
                    modifier = Modifier.weight(1f)
                )
                FeatureQuickPill(
                    icon = WearlyIcons.ShoppingBag,
                    label = "Wishlist",
                    onClick = { onNavigateToSubScreen("WISHLIST") },
                    testTag = "quick_nav_wishlist",
                    modifier = Modifier.weight(1f)
                )
                FeatureQuickPill(
                    icon = WearlyIcons.Luggage,
                    label = "Packing",
                    onClick = { onNavigateToSubScreen("PACKING") },
                    testTag = "quick_nav_packing",
                    modifier = Modifier.weight(1f)
                )
                FeatureQuickPill(
                    icon = WearlyIcons.CollectionsBookmark,
                    label = "Collections",
                    onClick = { onNavigateToSubScreen("COLLECTIONS") },
                    testTag = "quick_nav_collections",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. My Wardrobe Summary & Usage Statistics (Real Database Metrics Only)
        item {
            EditorialSectionHeader(
                overline = "PORTFOLIO OVERVIEW",
                title = "My Wardrobe Summary",
                actionLabel = "Full Analytics",
                onActionClick = { onNavigateToSubScreen("STATISTICS") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    label = "Clothing Items",
                    value = statistics.totalClothingItems.toString(),
                    sublabel = "${favoriteClothing.size} favorites",
                    onClick = onNavigateToWardrobe,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    label = "Saved Outfits",
                    value = statistics.totalOutfits.toString(),
                    sublabel = "${wearHistory.size} wear logs",
                    onClick = onNavigateToOutfits,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    label = "Closet Usage",
                    value = "${statistics.wardrobeUsagePercentage}%",
                    sublabel = "${appPreferences.currencySymbol}${String.format("%.0f", statistics.totalPurchaseValue)} value",
                    onClick = { onNavigateToSubScreen("STATISTICS") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Today's Selected Outfit
        item {
            EditorialSectionHeader(
                overline = "TODAY • $todayIso",
                title = "Today's Selected Outfit",
                actionLabel = "Calendar",
                onActionClick = onNavigateToCalendar
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (todayOutfit != null) {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutfitCollagePreview(
                            items = todayOutfit.items.map { it.second },
                            modifier = Modifier.size(104.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todayOutfit.outfit.occasion.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = todayOutfit.outfit.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${todayOutfit.items.size} pieces • Worn ${todayOutfit.outfit.wearCount}x",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onMarkOutfitWornToday(todayOutfit.outfit) },
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mark_today_outfit_worn_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mark Worn Today")
                            }
                        }
                    }
                }
            } else {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.CalendarToday,
                    title = "No Outfit Selected for Today",
                    subtitle = "Schedule a look on the Calendar or create a new combination from your digital wardrobe.",
                    primaryButtonText = "Plan Today's Look",
                    onPrimaryClick = onNavigateToCalendar,
                    testTag = "today_outfit_empty_state"
                )
            }
        }

        // 6. Recently Added Clothing
        item {
            EditorialSectionHeader(
                overline = "LATEST PIECES",
                title = "Recently Added Clothing",
                actionLabel = "View Closet",
                onActionClick = onNavigateToWardrobe
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (recentlyAdded.isEmpty()) {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.Checkroom,
                    title = "Your Digital Closet is Empty",
                    subtitle = "Add your shirts, trousers, dresses, shoes, and accessories to unlock outfit building and analytics.",
                    primaryButtonText = "Add First Clothing Piece",
                    onPrimaryClick = onQuickAddClothing,
                    testTag = "recent_clothing_empty_state"
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyAdded, key = { it.id }) { item ->
                        OutlinedCard(
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(148.dp)
                                .clickable { onClothingItemClick(item) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                GarmentThumbnailBox(
                                    photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                                    colorName = item.color,
                                    category = item.category,
                                    contentDescription = item.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.subcategory} • ${item.color}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Clothing Category Breakdown
        if (statistics.clothingByCategory.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    overline = "COMPOSITION",
                    title = "Clothing Category Breakdown"
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val total = statistics.totalClothingItems.coerceAtLeast(1)
                        statistics.clothingByCategory.forEach { (category, count) ->
                            val fraction = count.toFloat() / total.toFloat()
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "$count pcs (${(fraction * 100).toInt()}%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Upcoming Outfit Plans & Recently Worn Outfits
        item {
            EditorialSectionHeader(
                overline = "SCHEDULE & ROTATION",
                title = "Upcoming Plans & Recent Wear",
                actionLabel = "Calendar",
                onActionClick = onNavigateToCalendar
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (upcomingPlans.isEmpty() && recentlyWornHistory.isEmpty()) {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "No upcoming calendar plans or logged outfit wear yet. Schedule looks in the Calendar or mark an outfit as worn.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcomingPlans.forEach { (schedule, detailed) ->
                        OutlinedCard(
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToCalendar)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutfitCollagePreview(
                                    items = detailed.items.map { it.second },
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PLANNED • ${schedule.dateIso}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = detailed.outfit.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (schedule.occasionLabel.isNotBlank()) {
                                        Text(
                                            text = schedule.occasionLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    recentlyWornHistory.take(3).forEach { log ->
                        OutlinedCard(
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = WearlyIcons.History,
                                    contentDescription = "Worn log",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WORN ON ${log.dateIso}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = log.title,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                AssistChip(
                                    onClick = {},
                                    label = { Text(log.occasion) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 9. Quick Access to Favorites
        if (favoriteClothing.isNotEmpty() || favoriteOutfits.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    overline = "STARRED SIGNATURES",
                    title = "Favorites Quick Access"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favoriteClothing, key = { "fav_c_${it.id}" }) { item ->
                        OutlinedCard(
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(140.dp)
                                .clickable { onClothingItemClick(item) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                GarmentThumbnailBox(
                                    photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                                    colorName = item.color,
                                    category = item.category,
                                    contentDescription = item.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Worn ${item.wearCount}x",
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
private fun FeatureQuickPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    sublabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
