package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.ui.components.*
import com.example.viewmodel.WardrobeStatistics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    onClothingItemClick: (ClothingItem) -> Unit,
    onOpenNotifications: () -> Unit = {}
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val weatherReport = remember {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        when (month) {
            in 2..4 -> "19°C • Crisp Spring Breeze" to "Ideal for a structured trench or lightweight cashmere knit."
            in 5..7 -> "25°C • Golden Sunlit Warmth" to "Opt for breathable unbleached linen and tailored silk layers."
            in 8..10 -> "16°C • Autumn Atelier Air" to "Layer double-faced camel wool over fine merino and trousers."
            else -> "11°C • Cool Winter Elegance" to "Reach for structured wool outerwear, cashmere, and leather boots."
        }
    }

    var activeTipIndex by remember { mutableIntStateOf(0) }
    val editorialTips = remember {
        listOf(
            "Quiet Luxury: Pair three textures in one tonal family—cashmere, crisp poplin, and smooth calfskin—for effortless depth.",
            "Cost-Per-Wear: Rotating your least-worn outerwear twice this week lowers portfolio cost-per-wear while refreshing your silhouette.",
            "Proportion Balance: Anchor relaxed wide-leg trousers with a structured belt or fitted knit for an elongated editorial line.",
            "Monochrome Mastery: Combine warm ivory, oat, and camel shades with brushed gold hardware for an elevated daytime uniform.",
            "Capsule Efficiency: Curate five core tops and three tailored bottoms that interchange seamlessly across work and evening."
        )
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

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    var showFeedbackBanner by remember(statistics.totalClothingItems, statistics.totalOutfits, wearHistory.size) {
        mutableStateOf(
            WearlyFeedbackManager.shouldShowHomePrompt(
                context = context,
                totalItems = statistics.totalClothingItems,
                totalOutfits = statistics.totalOutfits,
                wearLogs = wearHistory.size
            )
        )
    }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var justMarkedWornToday by remember(wearHistory, todayIso) {
        mutableStateOf(wearHistory.any { it.dateIso == todayIso })
    }

    val uniqueDaysStyled = remember(wearHistory) {
        wearHistory.map { it.dateIso }.distinct().size
    }

    var showCategoryBreakdown by remember { mutableStateOf(false) }
    var showUpcomingAndHistory by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isRefreshing = true
            scope.launch {
                delay(450)
                activeTipIndex = (activeTipIndex + 1) % editorialTips.size
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_dashboard_list"),
            contentPadding = PaddingValues(start = WearlySpacing.screenMargin, end = WearlySpacing.screenMargin, top = WearlySpacing.lg, bottom = WearlySpacing.navBottomPadding),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
        // 1. Header: small "WEARLY" label, greeting, weather line. Bell and search as 44dp round buttons.
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "WEARLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    val nameSuffix = if (userProfile.displayName.isNotBlank()) ", ${userProfile.displayName}" else ""
                    Text(
                        text = "$greeting$nameSuffix",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = weatherReport.first,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenNotifications()
                            }
                            .testTag("notifications_center_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications Center",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        if (statistics.neverWornItems.isNotEmpty() || schedules.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenGlobalSearch()
                            }
                            .testTag("global_search_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search Wardrobe, Outfits, Brands & Plans",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 2. Atelier Brief hero card: ONE clear primary CTA ("Create Outfit") + secondary links
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(232.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_editorial_wardrobe_hero_1796455281219),
                        contentDescription = "Wearly Atelier Brief Editorial Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x551A1A1A),
                                        Color(0xE8141414)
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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (appPreferences.isWearlyProSubscribed) "WEARLY PRO ATELIER" else "ATELIER BRIEF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC9A66B),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onQuickAddClothing)
                                        .testTag("home_quick_add_clothing_button")
                                ) {
                                    Text(
                                        text = "+ Add Item",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Text(
                                text = todayOutfit?.outfit?.title ?: "Curate Your Look Today",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = weatherReport.second,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE6DFD5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onQuickCreateOutfit,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC9A66B),
                                    contentColor = Color(0xFF1A1A1A)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_create_outfit_shortcut")
                            ) {
                                Text(
                                    text = "Create Outfit",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TextButton(
                                onClick = onNavigateToCalendar,
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_plan_week_shortcut")
                            ) {
                                Text(
                                    text = "Plan Week",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick access: 2-column grid with generous 12dp breathing room
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeatureQuickCard(
                        icon = WearlyIcons.AutoAwesome,
                        label = "AI Stylist",
                        onClick = { onNavigateToSubScreen("AI_STYLIST") },
                        testTag = "quick_nav_ai_stylist",
                        highlighted = true,
                        modifier = Modifier.weight(1f)
                    )
                    FeatureQuickCard(
                        icon = WearlyIcons.CollectionsBookmark,
                        label = "Discover",
                        onClick = { onNavigateToSubScreen("DISCOVER") },
                        testTag = "quick_nav_discover",
                        highlighted = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeatureQuickCard(
                        icon = WearlyIcons.ShoppingBag,
                        label = "Wishlist",
                        onClick = { onNavigateToSubScreen("WISHLIST") },
                        testTag = "quick_nav_wishlist",
                        modifier = Modifier.weight(1f)
                    )
                    FeatureQuickCard(
                        icon = WearlyIcons.Luggage,
                        label = "Travel Packing",
                        onClick = { onNavigateToSubScreen("PACKING") },
                        testTag = "quick_nav_packing",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3b. Daily Styling Habit & Wardrobe Rotation Progress
        item {
            WearlyElevatedCard(
                onClick = { onNavigateToSubScreen("STATISTICS") },
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(WearlySpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(WearlySpacing.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WearlySpacing.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = WearlyIcons.StreakFlame,
                                        contentDescription = "Styling activity streak",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = if (uniqueDaysStyled == 0) {
                                        "Start Your Styling Streak"
                                    } else {
                                        "$uniqueDaysStyled ${if (uniqueDaysStyled == 1) "Day" else "Days"} Styled"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${statistics.wardrobeUsagePercentage}% of your closet rotated",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = if (justMarkedWornToday) "Logged Today" else "View Insights →",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (statistics.wardrobeUsagePercentage / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // 4. Style Note card: relaxed editorial note card without cramped fixed height
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    AnimatedContent(
                        targetState = activeTipIndex,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "EditorialTipTransition"
                    ) { tipIdx ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "STYLE NOTE • 0${tipIdx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = editorialTips[tipIdx],
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Start,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ask AI Stylist",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigateToSubScreen("AI_STYLIST") }
                                .padding(vertical = 6.dp, horizontal = 6.dp)
                        )
                        Text(
                            text = "Next Tip →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeTipIndex = (activeTipIndex + 1) % editorialTips.size }
                                .padding(vertical = 6.dp, horizontal = 6.dp)
                        )
                    }
                }
            }
        }

        // 5. My Wardrobe Summary & Usage Statistics
        item {
            EditorialSectionHeader(
                title = "Wardrobe Summary",
                actionLabel = "Statistics",
                onActionClick = { onNavigateToSubScreen("STATISTICS") }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMetricCard(
                    label = "Pieces",
                    value = statistics.totalClothingItems.toString(),
                    sublabel = "${favoriteClothing.size} favs",
                    onClick = onNavigateToWardrobe,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    label = "Outfits",
                    value = statistics.totalOutfits.toString(),
                    sublabel = "${wearHistory.size} worn",
                    onClick = onNavigateToOutfits,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    label = "Usage",
                    value = "${statistics.wardrobeUsagePercentage}%",
                    sublabel = "${appPreferences.currencySymbol}${String.format("%.0f", statistics.totalPurchaseValue)}",
                    onClick = { onNavigateToSubScreen("STATISTICS") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Trending Editorial Looks Carousel (Links to Discover & Outfit Studio)
        item {
            EditorialSectionHeader(
                title = "Trending Looks",
                actionLabel = "Explore",
                onActionClick = { onNavigateToSubScreen("DISCOVER") }
            )
            Spacer(modifier = Modifier.height(12.dp))
            val trendingCards = remember {
                listOf(
                    Triple("Champagne Cashmere & Wool", "Quiet Luxury • Autumn", "Double-faced camel coat, silk camisole, charcoal trousers"),
                    Triple("Architectural Evening Noir", "Soirée • Winter", "Structured noir blazer, merino turtleneck, brushed gold cuff"),
                    Triple("Riviera Unbleached Linen", "Resort Capsule • Summer", "Poplin linen shirting, sand tailored shorts, leather slides")
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(trendingCards) { (title, tag, desc) ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .width(248.dp)
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onNavigateToSubScreen("DISCOVER") }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tag.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 7. Today's Selected Outfit
        item {
            EditorialSectionHeader(
                title = "Outfit of the Day",
                actionLabel = "Calendar",
                onActionClick = onNavigateToCalendar
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (todayOutfit != null) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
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
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todayOutfit.outfit.occasion.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = todayOutfit.outfit.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${todayOutfit.items.size} pieces • Worn ${todayOutfit.outfit.wearCount}x",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    justMarkedWornToday = true
                                    onMarkOutfitWornToday(todayOutfit.outfit)
                                },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("mark_today_outfit_worn_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (justMarkedWornToday) "Worn Today ✓" else "Mark Worn Today",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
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

        // 8. Recently Added Clothing
        item {
            EditorialSectionHeader(
                title = "Recently Added",
                actionLabel = "View Closet",
                onActionClick = onNavigateToWardrobe
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (recentlyAdded.isEmpty()) {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.Checkroom,
                    title = "Your Digital Closet is Empty",
                    subtitle = "Add your shirts, trousers, dresses, shoes, and accessories to unlock outfit building and analytics.",
                    primaryButtonText = "Add First Piece",
                    onPrimaryClick = onQuickAddClothing,
                    testTag = "recent_clothing_empty_state"
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyAdded, key = { it.id }) { item ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(152.dp)
                                .clip(MaterialTheme.shapes.medium)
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

        // 9. Clothing Category Breakdown (collapsible to keep Home calm)
        if (statistics.clothingByCategory.isNotEmpty()) {
            item {
                WearlyExpandableSectionCard(
                    title = "Category Breakdown",
                    subtitle = "${statistics.clothingByCategory.size} categories • ${statistics.totalClothingItems} pieces",
                    expanded = showCategoryBreakdown,
                    onToggle = { showCategoryBreakdown = !showCategoryBreakdown },
                    toggleTestTag = "home_toggle_category_breakdown"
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
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$count pcs (${(fraction * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 10. Upcoming Outfit Plans & Recently Worn Outfits (progressive disclosure)
        item {
            WearlyExpandableSectionCard(
                title = "Upcoming Plans & Rotation",
                subtitle = "${upcomingPlans.size} scheduled • ${recentlyWornHistory.size} recent logs",
                expanded = showUpcomingAndHistory,
                onToggle = { showUpcomingAndHistory = !showUpcomingAndHistory },
                toggleTestTag = "home_toggle_upcoming_plans"
            ) {
                if (upcomingPlans.isEmpty() && recentlyWornHistory.isEmpty()) {
                    Text(
                        text = "No upcoming calendar plans or logged outfit wear yet. Schedule looks in the Calendar or mark an outfit as worn.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToCalendar,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Open Calendar", maxLines = 1, softWrap = false)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        upcomingPlans.forEach { (schedule, detailed) ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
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
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PLANNED • ${schedule.dateIso}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = detailed.outfit.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (schedule.occasionLabel.isNotBlank()) {
                                            Text(
                                                text = schedule.occasionLabel,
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

                        recentlyWornHistory.take(3).forEach { log ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${log.dateIso} • ${log.occasion}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = onNavigateToCalendar,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Open Calendar →", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // 11. Quick Access to Favorites
        if (favoriteClothing.isNotEmpty() || favoriteOutfits.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    overline = "STARRED SIGNATURES",
                    title = "Favorites"
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favoriteClothing, key = { "fav_c_${it.id}" }) { item ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(146.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onClothingItemClick(item) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                GarmentThumbnailBox(
                                    photoPath = item.thumbnailPath.ifEmpty { item.mainPhotoPath },
                                    colorName = item.color,
                                    category = item.category,
                                    contentDescription = item.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Worn ${item.wearCount}x",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // 12. Respectful one-time milestone rating / feedback card (stacked actions for 360dp safety)
        if (showFeedbackBanner) {
            item {
                WearlyElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(WearlySpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WearlySpacing.md)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = WearlyIcons.StarFilled,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Love organizing with Wearly?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Share a quick star rating or idea.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    WearlyFeedbackManager.dismissPrompt(context)
                                    showFeedbackBanner = false
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Later", maxLines = 1, softWrap = false)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showFeedbackDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text("Rate", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showFeedbackDialog) {
        WearlyFeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmitted = { showFeedbackBanner = false }
        )
    }
}

@Composable
internal fun FeatureQuickCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        },
        shadowElevation = 2.dp,
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .pressScaleFeedback(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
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
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
