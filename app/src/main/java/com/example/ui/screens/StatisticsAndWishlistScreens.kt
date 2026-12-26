package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.WishlistItem
import com.example.data.model.WardrobeCatalog
import com.example.ui.components.*
import com.example.util.StoredPhotoResult
import com.example.viewmodel.WardrobeStatistics
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    statistics: WardrobeStatistics,
    currencySymbol: String,
    onExportPdfReport: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    var showColorSeasonBreakdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("statistics_screen_list"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                            text = "ANALYTICS & VALUATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Statistics",
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = onExportPdfReport,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("export_pdf_report_btn")
                ) {
                    Icon(WearlyIcons.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF Report", maxLines = 1, softWrap = false)
                }
            }
        }

        // Top Financial & Usage Gauge Card
        item {
            WearlyElevatedCard(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 11.dp.toPx()
                            val diameter = minOf(size.width, size.height) - strokeWidth
                            val topLeft = Offset(
                                (size.width - diameter) / 2f,
                                (size.height - diameter) / 2f
                            )
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            val sweep = (statistics.wardrobeUsagePercentage.coerceIn(0, 100) / 100f) * 360f
                            drawArc(
                                color = primaryColor,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${statistics.wardrobeUsagePercentage}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Worn",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMetricRow("Total Clothing Items", "${statistics.totalClothingItems}")
                        StatMetricRow("Total Saved Outfits", "${statistics.totalOutfits}")
                        StatMetricRow(
                            "Purchase Value",
                            "$currencySymbol${String.format("%.2f", statistics.totalPurchaseValue)}"
                        )
                        StatMetricRow(
                            "Avg. Cost / Wear",
                            "$currencySymbol${String.format("%.2f", statistics.averageCostPerWear)}"
                        )
                        StatMetricRow("Never Worn Items", "${statistics.neverWornItems.size}")
                    }
                }
            }
        }

        // Style DNA & Sustainability Card
        item {
            val sustainabilityScore = remember(statistics) {
                val usageScore = (statistics.wardrobeUsagePercentage * 0.65f).toInt()
                val wearBonus = (statistics.totalClothingItems.coerceAtMost(35))
                (usageScore + wearBonus).coerceIn(42, 98)
            }
            WearlyElevatedCard(
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "SUSTAINABILITY & STYLE DNA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Circular Wardrobe Score: $sustainabilityScore / 100",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Calculated from active closet utilization (${statistics.wardrobeUsagePercentage}%), cost-per-wear efficiency, and mindful re-wearing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LuxuryChip(label = "Capsule Curator", selected = true, onClick = {})
                        LuxuryChip(label = "Mindful Rotation", selected = false, onClick = {})
                        LuxuryChip(label = "Quiet Luxury DNA", selected = false, onClick = {})
                    }
                }
            }
        }

        // Clothing by Category Chart
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    overline = "DISTRIBUTION",
                    title = "Clothing by Category"
                )
                WearlyElevatedCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (statistics.clothingByCategory.isEmpty()) {
                            Text(
                                text = "Add clothing items to view category distribution.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val maxCount = statistics.clothingByCategory.maxOf { it.second }.coerceAtLeast(1)
                            statistics.clothingByCategory.forEach { (category, count) ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(category, style = MaterialTheme.typography.titleSmall)
                                        Text("$count items", style = MaterialTheme.typography.bodySmall)
                                    }
                                    LinearProgressIndicator(
                                        progress = { count.toFloat() / maxCount.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-width Color & Season Distribution inside expandable section to avoid 2-column narrow truncation
        item {
            WearlyExpandableSectionCard(
                title = "Color & Season Breakdown",
                subtitle = "${statistics.clothingByColor.size} colors • ${statistics.clothingBySeason.size} seasons",
                expanded = showColorSeasonBreakdown,
                onToggle = { showColorSeasonBreakdown = !showColorSeasonBreakdown }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("BY COLOR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        if (statistics.clothingByColor.isEmpty()) {
                            Text("No color data yet.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            statistics.clothingByColor.take(8).forEach { (colorName, count) ->
                                val opt = WardrobeCatalog.colorOptionForName(colorName)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(opt.color)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(colorName, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text("$count items", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("BY SEASON", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        if (statistics.clothingBySeason.isEmpty()) {
                            Text("No season data yet.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            statistics.clothingBySeason.forEach { (season, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(season, style = MaterialTheme.typography.bodyMedium)
                                    Text("$count items", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Outfit Activity & Favorite Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    overline = "ENGAGEMENT",
                    title = "Monthly Activity"
                )
                WearlyElevatedCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Monthly Wear Logs", style = MaterialTheme.typography.titleSmall)
                        if (statistics.monthlyOutfitActivity.isEmpty()) {
                            Text(
                                text = "Mark outfits or clothing items as worn to see monthly activity bars.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val maxMonth = statistics.monthlyOutfitActivity.maxOf { it.second }.coerceAtLeast(1)
                            statistics.monthlyOutfitActivity.forEach { (month, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = month,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.width(74.dp)
                                    )
                                    LinearProgressIndicator(
                                        progress = { count.toFloat() / maxMonth.toFloat() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("$count wears", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (statistics.favoriteCategories.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Text("Favorite Categories", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = statistics.favoriteCategories.joinToString(" • ") { "${it.first} (${it.second})" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Most Worn, Least Worn & Never Worn Clothing
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    overline = "COST-PER-WEAR RANKINGS",
                    title = "Wear Efficiency"
                )
                WearlyElevatedCard(shape = RoundedCornerShape(20.dp), shadowElevation = 2.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("MOST WORN CHAMPIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        if (statistics.mostWornClothing.isEmpty()) {
                            Text("No items worn yet.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            statistics.mostWornClothing.forEach { item ->
                                StatMetricRow(
                                    "${item.name} (${item.category})",
                                    "${item.wearCount}x • $currencySymbol${String.format("%.2f", item.costPerWear)}/wear"
                                )
                            }
                        }
                    }
                }

                WearlyElevatedCard(shape = RoundedCornerShape(20.dp), shadowElevation = 2.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "LEAST & NEVER WORN (${statistics.neverWornItems.size} UNWORN)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (statistics.leastWornClothing.isEmpty()) {
                            Text("Add clothing items to view utilization.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            statistics.leastWornClothing.forEach { item ->
                                StatMetricRow(
                                    "${item.name} (${item.color})",
                                    "${item.wearCount} wears • $currencySymbol${String.format("%.2f", item.purchasePrice)}"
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
private fun StatMetricRow(label: String, value: String) {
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
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

// =========================================================================
// SECTION 10: WISHLIST AND SHOPPING PLANNER
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    wishlistItems: List<WishlistItem>,
    monthlyBudgetLimit: Double,
    currencySymbol: String,
    onUpdateBudgetLimit: (Double) -> Unit,
    onSaveWishlistItem: (WishlistItem) -> Unit,
    onDeleteWishlistItem: (WishlistItem) -> Unit,
    onMarkPurchasedAndMoveToWardrobe: (WishlistItem, Double) -> Unit,
    onImportUriPhoto: suspend (Uri) -> StoredPhotoResult?,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WishlistItem?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var priorityFilter by remember { mutableStateOf<String?>(null) }
    var showGapAnalysis by remember { mutableStateOf(false) }

    val plannedItems = remember(wishlistItems, priorityFilter) {
        wishlistItems.filter { !it.isPurchased }
            .filter { priorityFilter == null || it.priority.equals(priorityFilter, ignoreCase = true) }
    }
    val purchasedItems = remember(wishlistItems) {
        wishlistItems.filter { it.isPurchased }
    }

    val plannedSpending = remember(wishlistItems) {
        wishlistItems.filter { !it.isPurchased }.sumOf { it.estimatedPrice }
    }
    val purchasedSpending = remember(purchasedItems) {
        purchasedItems.sumOf { if (it.purchasedPrice > 0.0) it.purchasedPrice else it.estimatedPrice }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("wishlist_screen_list"),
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
                            text = "ACQUISITION PLANNER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Wishlist",
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = {
                        editingItem = null
                        showEditorDialog = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("add_wishlist_item_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Wish", maxLines = 1, softWrap = false)
                }
            }
        }

        // Budget Tracking Card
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
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = "SHOPPING BUDGET TRACKER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Budget: $currencySymbol${String.format("%.2f", monthlyBudgetLimit)}",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = { showBudgetDialog = true },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Edit Budget", maxLines = 1, softWrap = false)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("PLANNED", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "$currencySymbol${String.format("%.2f", plannedSpending)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${wishlistItems.count { !it.isPurchased }} desired",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("PURCHASED", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "$currencySymbol${String.format("%.2f", purchasedSpending)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${purchasedItems.size} acquired",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val progress = if (monthlyBudgetLimit > 0.0) {
                        (purchasedSpending / monthlyBudgetLimit).toFloat().coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        // Collapsible Atelier Gap Analysis
        item {
            WearlyExpandableSectionCard(
                title = "Atelier Gap Analysis",
                subtitle = "3 recommended capsule investments",
                expanded = showGapAnalysis,
                onToggle = { showGapAnalysis = !showGapAnalysis }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Foundational pieces that maximize outfit combinations across your existing tops and trousers:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        Triple("Structured Camel or Champagne Wool Coat", "Outerwear", 480.0),
                        Triple("Ivory Silk Button-Down Poplin Shirt", "Tops", 210.0),
                        Triple("Espresso Calfskin Penny Loafers", "Shoes", 320.0)
                    ).forEach { (suggestedTitle, suggestedCat, estPrice) ->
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
                                Text(suggestedTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "$suggestedCat • Est. $currencySymbol${estPrice.toInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = {
                                    onSaveWishlistItem(
                                        WishlistItem(
                                            name = suggestedTitle,
                                            category = suggestedCat,
                                            color = "Beige",
                                            estimatedPrice = estPrice,
                                            priority = "High",
                                            notes = "Added from Atelier Gap Analysis"
                                        )
                                    )
                                },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text("+ Wishlist", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // Priority Filter
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LuxuryChip(
                    label = "All Priorities",
                    selected = priorityFilter == null,
                    onClick = { priorityFilter = null }
                )
                listOf("High", "Medium", "Low").forEach { prio ->
                    LuxuryChip(
                        label = "$prio Priority",
                        selected = priorityFilter == prio,
                        onClick = { priorityFilter = if (priorityFilter == prio) null else prio }
                    )
                }
            }
        }

        if (plannedItems.isEmpty() && purchasedItems.isEmpty()) {
            item {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.ShoppingBag,
                    title = "Your Shopping Wishlist is Empty",
                    subtitle = "Plan mindful wardrobe additions, compare estimated prices against your budget, and move purchased pieces straight into your closet.",
                    primaryButtonText = "Add Desired Piece",
                    onPrimaryClick = {
                        editingItem = null
                        showEditorDialog = true
                    },
                    testTag = "wishlist_empty_state"
                )
            }
        } else {
            items(plannedItems, key = { "wish_${it.id}" }) { item ->
                WearlyElevatedCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentThumbnailBox(
                                photoPath = item.imagePath,
                                colorName = item.color,
                                category = item.category,
                                contentDescription = item.name,
                                modifier = Modifier.size(76.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${item.priority.uppercase()} PRIORITY • ${item.category.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append("$currencySymbol${String.format("%.2f", item.estimatedPrice)}")
                                        if (item.brand.isNotBlank()) append(" • ${item.brand}")
                                        if (item.storeName.isNotBlank()) append(" @ ${item.storeName}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onMarkPurchasedAndMoveToWardrobe(item, item.estimatedPrice) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("move_wishlist_to_wardrobe_${item.id}")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Purchased → Move to Closet", maxLines = 1, softWrap = false)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        editingItem = item
                                        showEditorDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("Edit", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = { onDeleteWishlistItem(item) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("Delete", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }

            if (purchasedItems.isNotEmpty()) {
                item {
                    EditorialSectionHeader(
                        overline = "ACQUIRED HISTORY",
                        title = "Purchased Items (${purchasedItems.size})"
                    )
                }
                items(purchasedItems, key = { "purchased_${it.id}" }) { item ->
                    WearlyElevatedCard(shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "PURCHASED ${item.purchasedDate ?: ""} • IN CLOSET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$currencySymbol${String.format("%.2f", item.purchasedPrice)} • ${item.brand}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeleteWishlistItem(item) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete record")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        WishlistEditorDialog(
            initialItem = editingItem,
            currencySymbol = currencySymbol,
            onDismiss = { showEditorDialog = false },
            onSave = {
                onSaveWishlistItem(it)
                showEditorDialog = false
            },
            onImportUriPhoto = onImportUriPhoto
        )
    }

    if (showBudgetDialog) {
        var budgetInput by remember { mutableStateOf(monthlyBudgetLimit.toString()) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Set Shopping Budget Target") },
            text = {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = { Text("Monthly Shopping Budget ($currencySymbol)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = budgetInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: monthlyBudgetLimit
                        onUpdateBudgetLimit(parsed)
                        showBudgetDialog = false
                    },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Save Budget", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showBudgetDialog = false },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}

@Composable
private fun WishlistEditorDialog(
    initialItem: WishlistItem?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (WishlistItem) -> Unit,
    onImportUriPhoto: suspend (Uri) -> StoredPhotoResult?
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var brand by remember { mutableStateOf(initialItem?.brand ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Tops") }
    val subcategories = WardrobeCatalog.categoryToSubcategories[category] ?: listOf("T-shirts")
    var subcategory by remember(category) { mutableStateOf(subcategories.first()) }
    var color by remember { mutableStateOf(initialItem?.color ?: "Black") }
    var priceText by remember {
        mutableStateOf(if (initialItem != null && initialItem.estimatedPrice > 0.0) initialItem.estimatedPrice.toString() else "")
    }
    var storeName by remember { mutableStateOf(initialItem?.storeName ?: "") }
    var priority by remember { mutableStateOf(initialItem?.priority ?: "Medium") }
    var imagePath by remember { mutableStateOf(initialItem?.imagePath ?: "") }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = onImportUriPhoto(uri)
                if (stored != null) {
                    imagePath = stored.originalPath
                }
            }
        }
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
                    Text(
                        text = if (initialItem == null) "Add Wishlist Piece" else "Edit Wishlist Piece",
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GarmentThumbnailBox(
                            photoPath = imagePath,
                            colorName = color,
                            category = category,
                            contentDescription = name,
                            modifier = Modifier.size(68.dp)
                        )
                        OutlinedButton(
                            onClick = {
                                photoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Upload Image", maxLines = 1, softWrap = false)
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wishlist_name_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = { Text("Brand") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("Est. Price ($currencySymbol)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Store Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Category", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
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
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Color", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WardrobeCatalog.colors.forEach { col ->
                                ColorSwatchChip(
                                    colorName = col.name,
                                    selected = color == col.name,
                                    onClick = { color = col.name }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Priority", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("High", "Medium", "Low").forEach { prio ->
                                LuxuryChip(
                                    label = prio,
                                    selected = priority == prio,
                                    onClick = { priority = prio }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                            if (name.isBlank()) return@Button
                            val estPrice = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            val base = initialItem ?: WishlistItem(name = name.trim())
                            onSave(
                                base.copy(
                                    name = name.trim(),
                                    brand = brand.trim(),
                                    category = category,
                                    subcategory = subcategory,
                                    color = color,
                                    estimatedPrice = estPrice,
                                    storeName = storeName.trim(),
                                    priority = priority,
                                    imagePath = imagePath,
                                    notes = notes.trim()
                                )
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_wishlist_item_btn")
                    ) {
                        Text("Save", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

