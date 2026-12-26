package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClothingItem
import com.example.data.local.Outfit
import com.example.data.local.Reminder
import com.example.data.local.WearHistory
import com.example.ui.components.LuxuryChip
import com.example.ui.components.WearlyCardSkeleton
import com.example.ui.components.WearlyElevatedCard
import com.example.ui.components.WearlyExpandableSectionCard
import com.example.ui.components.WearlyIcons
import com.example.ui.components.WearlySpacing
import com.example.viewmodel.AiStylistUiState
import com.example.viewmodel.StylistChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStylistChatScreen(
    messages: List<StylistChatMessage>,
    chatState: AiStylistUiState,
    wardrobeItems: List<ClothingItem>,
    styleDnaSummary: String,
    onSendMessage: (String, Bitmap?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var inputText by remember { mutableStateOf("") }
    var lastSentPrompt by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showPrompts by remember { mutableStateOf(messages.isEmpty()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val raw = BitmapFactory.decodeStream(stream)
                            if (raw != null && (raw.width > 1024 || raw.height > 1024)) {
                                val ratio = minOf(1024f / raw.width, 1024f / raw.height)
                                Bitmap.createScaledBitmap(
                                    raw,
                                    (raw.width * ratio).toInt().coerceAtLeast(1),
                                    (raw.height * ratio).toInt().coerceAtLeast(1),
                                    true
                                )
                            } else raw
                        }
                    }.getOrNull()
                }
                attachedBitmap = bmp
            }
        }
    }

    val quickPrompts = listOf(
        "Style me for an Evening Gallery Opening",
        "Build a 5-piece Weekend Capsule from my closet",
        "Best color pairings for Champagne Gold & Charcoal",
        "Rainy Autumn Executive Look",
        "What foundational luxury piece is missing from my closet?"
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "WEARLY • AI ATELIER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Personal AI Stylist",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_stylist_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showPrompts = !showPrompts },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (showPrompts) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showPrompts) "Hide Prompts" else "Prompts", maxLines = 1, softWrap = false)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 20.dp, end = 20.dp, bottom = 140.dp)
        ) {
            AnimatedVisibility(visible = showPrompts || messages.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPrompts.forEach { prompt ->
                        LuxuryChip(
                            label = prompt,
                            selected = false,
                            leadingIcon = WearlyIcons.AutoAwesome,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                lastSentPrompt = prompt
                                showPrompts = false
                                onSendMessage(prompt, attachedBitmap)
                                attachedBitmap = null
                            }
                        )
                    }
                }
            }

            // Chat History List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("ai_stylist_messages_list"),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 22.dp,
                                topEnd = 22.dp,
                                bottomStart = if (msg.isUser) 22.dp else 6.dp,
                                bottomEnd = if (msg.isUser) 6.dp else 22.dp
                            ),
                            color = if (msg.isUser) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shadowElevation = if (msg.isUser) 0.dp else 1.dp,
                            modifier = Modifier.widthIn(max = 330.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                if (!msg.isUser) {
                                    Text(
                                        text = "ATELIER STYLIST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                if (msg.hasAttachedPhoto) {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = Color.Black.copy(alpha = 0.14f),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Text(
                                            text = "Garment Photo Attached for Review",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }

                when (chatState) {
                    is AiStylistUiState.Loading -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                WearlyCardSkeleton()
                                Text(
                                    text = "Curating bespoke styling notes from your wardrobe (${wardrobeItems.size} pieces)...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    is AiStylistUiState.Streaming -> {
                        item {
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(20.dp),
                                shadowElevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "ATELIER STYLIST • COMPOSING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = chatState.partialReply,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                    is AiStylistUiState.Error -> {
                        item {
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(16.dp),
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                border = null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chatState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    if (lastSentPrompt.isNotBlank()) {
                                        TextButton(
                                            onClick = { onSendMessage(lastSentPrompt, null) },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("Retry", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }

            // Attached Image Preview Bar
            if (attachedBitmap != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                bitmap = attachedBitmap!!.asImageBitmap(),
                                contentDescription = "Attached Garment Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Text(
                                text = "Photo ready for AI feedback",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        IconButton(
                            onClick = { attachedBitmap = null },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Photo")
                        }
                    }
                }
            }

            // Composer Bar with Image Upload & Send
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalIconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_stylist_attach_photo_btn")
                ) {
                    Icon(
                        imageVector = WearlyIcons.AddAPhoto,
                        contentDescription = "Upload photo for styling feedback"
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Style me for...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_stylist_input_field")
                )

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        lastSentPrompt = inputText
                        showPrompts = false
                        onSendMessage(inputText, attachedBitmap)
                        inputText = ""
                        attachedBitmap = null
                    },
                    enabled = (inputText.isNotBlank() || attachedBitmap != null) &&
                        chatState !is AiStylistUiState.Loading &&
                        chatState !is AiStylistUiState.Streaming,
                    shape = CircleShape,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_stylist_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send to AI Stylist"
                    )
                }
            }
        }
    }
}

private data class EditorialLookbookPost(
    val id: String,
    val creatorName: String,
    val creatorHandle: String,
    val title: String,
    val boardTag: String,
    val season: String,
    val occasion: String,
    val description: String,
    val pieces: List<String>,
    val initialLikes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverExploreScreen(
    onSaveEditorialToOutfits: (Outfit) -> Unit,
    onOpenAiStylist: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val posts = remember {
        listOf(
            EditorialLookbookPost(
                id = "post_1",
                creatorName = "Camille Laurent",
                creatorHandle = "@camille.atelier • Paris",
                title = "Champagne Cashmere & Charcoal Wool",
                boardTag = "Quiet Luxury",
                season = "Autumn",
                occasion = "Work",
                description = "Double-faced camel coat layered over an ivory silk camisole and wide-leg charcoal trousers. Effortless proportion.",
                pieces = listOf("Double-Faced Camel Coat", "Ivory Silk Camisole", "Pleated Charcoal Wool Trousers", "Espresso Calfskin Loafers"),
                initialLikes = 428
            ),
            EditorialLookbookPost(
                id = "post_2",
                creatorName = "Soren Lindqvist",
                creatorHandle = "@soren.minimal • Stockholm",
                title = "Architectural Monochrome Evening",
                boardTag = "Evening Soirée",
                season = "Winter",
                occasion = "Party",
                description = "Structured noir blazer with a fine merino turtleneck and brushed gold cuff accents for gallery nights.",
                pieces = listOf("Structured Noir Wool Blazer", "Fine Merino Turtleneck", "Tailored Straight Trousers", "Chelsea Boots"),
                initialLikes = 319
            ),
            EditorialLookbookPost(
                id = "post_3",
                creatorName = "Elena Rostova",
                creatorHandle = "@elena.riviera • Milan",
                title = "Riviera Linen & Warm Alabaster",
                boardTag = "Resort Capsule",
                season = "Summer",
                occasion = "Travel",
                description = "Breathable unbleached linen shirting paired with sand tailored shorts and woven leather sandals.",
                pieces = listOf("Oversized Linen Poplin Shirt", "Sand Tailored Belted Shorts", "Woven Leather Slides", "Tortoise Sunglasses"),
                initialLikes = 512
            ),
            EditorialLookbookPost(
                id = "post_4",
                creatorName = "Julian Vance",
                creatorHandle = "@julian.archive • New York",
                title = "Off-Duty Trench & Selvedge Denim",
                boardTag = "Trending Street",
                season = "Spring",
                occasion = "Casual",
                description = "Belted gabardine trench coat worn relaxed over a heavyweight white tee and vintage ecru denim.",
                pieces = listOf("Gabardine Trench Coat", "Heavyweight Supima Tee", "Ecru Selvedge Denim", "Suede Desert Boots"),
                initialLikes = 276
            )
        )
    }

    var selectedBoardFilter by remember { mutableStateOf("All") }
    val likedIds = remember { mutableStateListOf<String>() }
    val savedIds = remember { mutableStateListOf<String>() }
    val followedHandles = remember { mutableStateListOf("@camille.atelier • Paris") }
    val expandedPiecesMap = remember { mutableStateMapOf<String, Boolean>() }
    val commentsByPost = remember {
        mutableStateMapOf(
            "post_1" to listOf("The drape on the camel coat is timeless.", "Perfection for autumn meetings."),
            "post_2" to listOf("Clean silhouette and gold hardware.")
        )
    }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var newCommentText by remember { mutableStateOf("") }

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isRefreshingFeed by remember { mutableStateOf(false) }

    val filteredPosts = remember(posts, selectedBoardFilter) {
        if (selectedBoardFilter == "All") posts else posts.filter { it.boardTag == selectedBoardFilter }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "EDITORIAL CURATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Discover",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("discover_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onOpenAiStylist,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(WearlyIcons.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ask AI Stylist", maxLines = 1, softWrap = false)
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshingFeed,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                isRefreshingFeed = true
                scope.launch {
                    delay(420)
                    isRefreshingFeed = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("discover_feed_list"),
                contentPadding = PaddingValues(
                    start = WearlySpacing.screenMargin,
                    end = WearlySpacing.screenMargin,
                    top = WearlySpacing.md,
                    bottom = WearlySpacing.navBottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Quiet Luxury", "Evening Soirée", "Resort Capsule", "Trending Street").forEach { board ->
                            LuxuryChip(
                                label = board,
                                selected = selectedBoardFilter == board,
                                onClick = { selectedBoardFilter = board }
                            )
                        }
                    }
                }

                items(filteredPosts, key = { it.id }) { post ->
                    val isLiked = post.id in likedIds
                    val isSaved = post.id in savedIds
                    val isFollowing = post.creatorHandle in followedHandles
                    val postComments = commentsByPost[post.id].orEmpty()
                    val isPiecesExpanded = expandedPiecesMap[post.id] == true

                    WearlyElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                        text = post.creatorName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = post.creatorHandle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (isFollowing) {
                                            followedHandles.remove(post.creatorHandle)
                                        } else {
                                            followedHandles.add(post.creatorHandle)
                                            onShowMessage("Following ${post.creatorName}")
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text(if (isFollowing) "Following" else "Follow", maxLines = 1, softWrap = false)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(MaterialTheme.shapes.large)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_editorial_wardrobe_hero_1796455281219),
                                    contentDescription = post.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = post.boardTag.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = post.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Collapsible Featured Pieces Breakdown
                            WearlyExpandableSectionCard(
                                title = "Featured Pieces",
                                subtitle = "${post.pieces.size} silhouette items",
                                expanded = isPiecesExpanded,
                                onToggle = { expandedPiecesMap[post.id] = !isPiecesExpanded }
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    post.pieces.forEach { piece ->
                                        Text(
                                            text = "• $piece",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }

                            // Clean non-crowded action bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            if (isLiked) likedIds.remove(post.id) else likedIds.add(post.id)
                                        },
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Like Look",
                                            tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${post.initialLikes + if (isLiked) 1 else 0}", maxLines = 1, softWrap = false)
                                    }

                                    TextButton(
                                        onClick = { activeCommentPostId = post.id },
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text("Notes (${postComments.size})", maxLines = 1, softWrap = false)
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (!isSaved) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            savedIds.add(post.id)
                                            onSaveEditorialToOutfits(
                                                Outfit(
                                                    title = post.title,
                                                    occasion = post.occasion,
                                                    season = post.season,
                                                    description = "Saved from Discover (${post.creatorName}): ${post.pieces.joinToString(", ")}"
                                                )
                                            )
                                            onShowMessage("Saved '${post.title}' to your Outfits Lookbook.")
                                        }
                                    },
                                    enabled = !isSaved,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isSaved) "In Lookbook" else "Save Look", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeCommentPostId?.let { postId ->
        val post = posts.firstOrNull { it.id == postId }
        val comments = commentsByPost[postId].orEmpty()
        AlertDialog(
            onDismissRequest = { activeCommentPostId = null },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(24.dp),
            title = { Text(post?.title ?: "Editorial Notes") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    comments.forEach { note ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        label = { Text("Add your styling note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            commentsByPost[postId] = comments + newCommentText.trim()
                            newCommentText = ""
                        }
                    },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Post Note", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { activeCommentPostId = null },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Done", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}

@Composable
fun NotificationsCenterDialog(
    reminders: List<Reminder>,
    wearHistory: List<WearHistory>,
    unwornCount: Int,
    onDismiss: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToAiStylist: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Atelier Notifications", style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onNavigateToAiStylist()
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "STYLIST BRIEFING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (unwornCount > 0) {
                                "You have $unwornCount unworn pieces ready for rotation. Tap to ask your AI Stylist for a fresh pairing."
                            } else {
                                "Your wardrobe rotation is balanced. Tap for a seasonal lookbook refresh."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (reminders.isEmpty()) {
                    Text(
                        text = "No active outfit or travel packing reminders scheduled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    reminders.take(4).forEach { rem ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onNavigateToCalendar()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${rem.reminderType.uppercase()} • ${rem.targetDateIso} ${rem.targetTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(text = rem.title, style = MaterialTheme.typography.titleSmall)
                                if (rem.message.isNotBlank()) {
                                    Text(
                                        text = rem.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (wearHistory.isNotEmpty()) {
                    val latest = wearHistory.first()
                    Text(
                        text = "Last logged wear: ${latest.title} on ${latest.dateIso}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Text("Close", maxLines = 1, softWrap = false)
            }
        }
    )
}

