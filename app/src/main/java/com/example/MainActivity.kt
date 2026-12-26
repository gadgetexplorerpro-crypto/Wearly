package com.example

import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.reauthenticateWithGoogle
import com.example.auth.signOutWithCredentialClear
import com.example.data.local.ClothingItem
import com.example.data.repository.WearlyAccountRepository
import com.example.ui.components.WearlyIcons
import com.example.ui.screens.*
import com.example.ui.theme.WearlyTheme
import com.example.util.WearlyLegalConfig
import com.example.util.configureAppCheck
import com.example.viewmodel.WearlyAccountViewModel
import com.example.viewmodel.WearlyAiStylistViewModel
import com.example.viewmodel.WearlyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class MainNavSection(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("HOME", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    WARDROBE("WARDROBE", "Closet", WearlyIcons.CheckroomFilled, WearlyIcons.Checkroom, "nav_tab_wardrobe"),
    CALENDAR("CALENDAR", "Plan", WearlyIcons.CalendarMonthFilled, WearlyIcons.CalendarMonth, "nav_tab_calendar"),
    OUTFITS("OUTFITS", "Create", WearlyIcons.AutoAwesomeFilled, WearlyIcons.AutoAwesome, "nav_tab_outfits"),
    PROFILE("PROFILE", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: WearlyViewModel = viewModel()
            val appPreferences by viewModel.appPreferences.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val resolvedDark = when (appPreferences.themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> systemDark
            }

            val view = androidx.compose.ui.platform.LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !resolvedDark
                    controller.isAppearanceLightNavigationBars = !resolvedDark
                }
            }

            WearlyTheme(
                themeMode = appPreferences.themeMode,
                accentPalette = appPreferences.accentPalette
            ) {
                val auth = Firebase.auth
                val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
                val user = currentUser
                if (user == null) {
                    WearlyAuthScreen(onAuthSuccess = {})
                } else {
                    val aiStylistViewModel: WearlyAiStylistViewModel = viewModel()
                    val uid = user.uid
                    key(uid) {
                        val accountViewModel: WearlyAccountViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY]) {
                                        "APPLICATION_KEY missing from CreationExtras"
                                    }
                                    val databaseId = app.getString(R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(databaseId)
                                    WearlyAccountViewModel(
                                        accountRepository = WearlyAccountRepository(db, Firebase.auth),
                                        currentUserId = uid
                                    )
                                }
                            }
                        )
                        WearlyAppRoot(
                            viewModel = viewModel,
                            accountViewModel = accountViewModel,
                            aiStylistViewModel = aiStylistViewModel,
                            firebaseUser = user
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WearlyAppRoot(
    viewModel: WearlyViewModel,
    accountViewModel: WearlyAccountViewModel,
    aiStylistViewModel: WearlyAiStylistViewModel,
    firebaseUser: FirebaseUser
) {
    val clothingItems by viewModel.clothingItems.collectAsStateWithLifecycle()
    val outfitsDetailed by viewModel.outfitsDetailed.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val wearHistory by viewModel.wearHistory.collectAsStateWithLifecycle()
    val wishlistItems by viewModel.wishlistItems.collectAsStateWithLifecycle()
    val collectionsDetailed by viewModel.collectionsDetailed.collectAsStateWithLifecycle()
    val tripsDetailed by viewModel.tripsDetailed.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val appPreferences by viewModel.appPreferences.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val statistics by viewModel.statistics.collectAsStateWithLifecycle()
    val ruleSuggestions by viewModel.ruleBasedSuggestions.collectAsStateWithLifecycle()
    val selectedOccasion by viewModel.suggestionOccasionFilter.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.suggestionSeasonFilter.collectAsStateWithLifecycle()
    val suggestionFavoritesOnly by viewModel.suggestionFavoritesOnly.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val stylistMessages by aiStylistViewModel.messages.collectAsStateWithLifecycle()
    val stylistChatState by aiStylistViewModel.chatState.collectAsStateWithLifecycle()
    val aiBlueprintState by aiStylistViewModel.outfitBlueprintState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }
    }

    var currentMainTab by rememberSaveable { mutableStateOf(MainNavSection.HOME) }
    var activeSubScreen by rememberSaveable { mutableStateOf<String?>(null) } // AI_STYLIST, DISCOVER, STATISTICS, WISHLIST, PACKING, COLLECTIONS, PRIVACY, TERMS, DELETION
    var showGlobalSearch by rememberSaveable { mutableStateOf(false) }
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }
    var showQuickAddSheet by rememberSaveable { mutableStateOf(false) }
    var triggerAddClothingDialog by rememberSaveable { mutableStateOf(false) }
    var triggerCreateOutfitDialog by rememberSaveable { mutableStateOf(false) }
    var itemToInspectFromHome by remember { mutableStateOf<ClothingItem?>(null) }

    // Return to Home tab when pressing system Back from secondary tabs
    BackHandler(enabled = activeSubScreen == null && currentMainTab != MainNavSection.HOME) {
        currentMainTab = MainNavSection.HOME
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val accountState by accountViewModel.accountState.collectAsStateWithLifecycle()
    val isAccountBusy by accountViewModel.isBusy.collectAsStateWithLifecycle()

    val styleQuizProfile = remember { WearlyOnboardingManager.loadQuizProfile(context) }
    val styleDnaSummary = remember(styleQuizProfile) {
        "${styleQuizProfile.genderExpression} | Styles: ${styleQuizProfile.signatureStyles.joinToString(", ")} | Palette: ${styleQuizProfile.palettePreference.joinToString(", ")}"
    }

    LaunchedEffect(firebaseUser.uid) {
        accountViewModel.ensureInitialized(
            displayName = firebaseUser.displayName ?: userProfile.displayName,
            email = firebaseUser.email,
            photoUrl = firebaseUser.photoUrl?.toString(),
            wardrobeCount = clothingItems.size,
            outfitCount = outfitsDetailed.size
        )
    }

    fun triggerDeleteDataOnly() {
        accountViewModel.deleteDataOnly(
            deleteLocalData = { viewModel.repository.deleteAllPersonalData() },
            onComplete = { result ->
                result.fold(
                    onSuccess = {
                        viewModel.showMessage("All local and cloud wardrobe data deleted. Account retained.")
                    },
                    onFailure = { err ->
                        viewModel.showMessage("Local data erased; cloud sync note: ${err.message}")
                    }
                )
            }
        )
    }

    fun triggerDeleteAccountPermanently() {
        accountViewModel.deleteAccountPermanently(
            deleteLocalData = { viewModel.repository.deleteAllPersonalData() },
            onReauthRequired = {
                scope.launch {
                    viewModel.showMessage("Please confirm Google Sign-In to complete permanent account deletion.")
                    val reauth = reauthenticateWithGoogle(context, credentialManager)
                    reauth.fold(
                        onSuccess = {
                            accountViewModel.deleteAccountPermanently(
                                deleteLocalData = { viewModel.repository.deleteAllPersonalData() },
                                onReauthRequired = {
                                    viewModel.showMessage("Re-authentication required. Please sign out and sign in again to delete account.")
                                },
                                onComplete = { finalResult ->
                                    finalResult.fold(
                                        onSuccess = {
                                            signOutWithCredentialClear(credentialManager, scope)
                                        },
                                        onFailure = { err ->
                                            viewModel.showMessage("Account deletion failed: ${err.message}")
                                        }
                                    )
                                }
                            )
                        },
                        onFailure = { err ->
                            viewModel.showMessage(err.message ?: "Re-authentication cancelled.")
                        }
                    )
                }
            },
            onComplete = { result ->
                result.fold(
                    onSuccess = {
                        signOutWithCredentialClear(credentialManager, scope)
                    },
                    onFailure = { err ->
                        viewModel.showMessage("Account deletion failed: ${err.message}")
                    }
                )
            }
        )
    }

    // App Lock Guard (Android BiometricPrompt / Device Credential + PIN fallback)
    var isAppUnlocked by rememberSaveable { mutableStateOf(false) }
    if (appPreferences.appLockEnabled && !isAppUnlocked && appPreferences.appLockPin.isNotBlank()) {
        AppLockAuthGateScreen(
            expectedPin = appPreferences.appLockPin,
            onUnlocked = { isAppUnlocked = true }
        )
        return
    }

    val todayIso = remember { viewModel.todayIsoDate() }
    val haptic = LocalHapticFeedback.current
    val fabPrefs = remember(context) {
        context.getSharedPreferences("wearly_floating_fab_prefs", android.content.Context.MODE_PRIVATE)
    }
    var fabNormX by rememberSaveable {
        mutableFloatStateOf(fabPrefs.getFloat("fab_norm_x", 0.5f).coerceIn(0f, 1f))
    }
    var fabNormY by rememberSaveable {
        mutableFloatStateOf(fabPrefs.getFloat("fab_norm_y", 1.0f).coerceIn(0f, 1f))
    }

    fun updateFabNormalizedPosition(newX: Float, newY: Float) {
        val clampedX = newX.coerceIn(0f, 1f)
        val clampedY = newY.coerceIn(0f, 1f)
        fabNormX = clampedX
        fabNormY = clampedY
        fabPrefs.edit()
            .putFloat("fab_norm_x", clampedX)
            .putFloat("fab_norm_y", clampedY)
            .apply()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                        .testTag("main_navigation_rail")
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    FloatingActionButton(
                        onClick = { showQuickAddSheet = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("rail_plus_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Quick Add")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    MainNavSection.entries.forEach { section ->
                        val isSelected = activeSubScreen == null && currentMainTab == section
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeSubScreen = null
                                currentMainTab = section
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) section.selectedIcon else section.unselectedIcon,
                                    contentDescription = section.label
                                )
                            },
                            label = { Text(section.label) },
                            modifier = Modifier.testTag(section.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = if (useNavRail) 16.dp else 136.dp)
                    )
                }
            ) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val viewportWidth = maxWidth
                    val viewportHeight = maxHeight

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        val navStateKey = activeSubScreen ?: "TAB_${currentMainTab.name}"
                        AnimatedContent(
                            targetState = navStateKey,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(240)) +
                                    scaleIn(initialScale = 0.99f, animationSpec = tween(240)))
                                    .togetherWith(fadeOut(animationSpec = tween(170)))
                            },
                            label = "WearlyMainScreenTransition"
                        ) { targetScreen ->
                            when (targetScreen) {
                                "AI_STYLIST" -> {
                                    AiStylistChatScreen(
                                        messages = stylistMessages,
                                        chatState = stylistChatState,
                                        wardrobeItems = clothingItems,
                                        styleDnaSummary = styleDnaSummary,
                                        onSendMessage = { prompt, bmp ->
                                            aiStylistViewModel.sendStylistMessage(
                                                userPrompt = prompt,
                                                wardrobeItems = clothingItems,
                                                styleDnaSummary = styleDnaSummary,
                                                attachedBitmap = bmp
                                            )
                                        },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "DISCOVER" -> {
                                    DiscoverExploreScreen(
                                        onSaveEditorialToOutfits = { outfit ->
                                            viewModel.saveOutfit(outfit, emptyList())
                                        },
                                        onOpenAiStylist = { activeSubScreen = "AI_STYLIST" },
                                        onShowMessage = { viewModel.showMessage(it) },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "STATISTICS" -> {
                                    StatisticsScreen(
                                        statistics = statistics,
                                        currencySymbol = appPreferences.currencySymbol,
                                        onExportPdfReport = { viewModel.exportPdfWardrobeReport() },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "WISHLIST" -> {
                                    WishlistScreen(
                                        wishlistItems = wishlistItems,
                                        monthlyBudgetLimit = userProfile.monthlyShoppingBudget,
                                        currencySymbol = appPreferences.currencySymbol,
                                        onUpdateBudgetLimit = { newLimit ->
                                            viewModel.saveUserProfile(userProfile.copy(monthlyShoppingBudget = newLimit))
                                        },
                                        onSaveWishlistItem = { viewModel.saveWishlistItem(it) },
                                        onDeleteWishlistItem = { viewModel.deleteWishlistItem(it) },
                                        onMarkPurchasedAndMoveToWardrobe = { item, price ->
                                            viewModel.markWishlistPurchasedAndMoveToWardrobe(item, price)
                                        },
                                        onImportUriPhoto = { viewModel.importUriPhoto(it) },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "PACKING" -> {
                                    PackingScreen(
                                        tripsDetailed = tripsDetailed,
                                        clothingItems = clothingItems,
                                        outfitsDetailed = outfitsDetailed,
                                        todayIso = todayIso,
                                        onCreateTrip = { trip, outfitIds, clothingIds ->
                                            viewModel.saveTrip(trip, outfitIds, clothingIds)
                                        },
                                        onDuplicateFromTemplate = { tpl, title, dep, ret ->
                                            viewModel.duplicateTripFromTemplate(tpl, title, dep, ret)
                                        },
                                        onAddPackingItem = { tripId, label, cat, cId, oId ->
                                            viewModel.addPackingChecklistItem(tripId, label, cat, cId, oId)
                                        },
                                        onTogglePackingItem = { viewModel.togglePackingItem(it) },
                                        onDeletePackingItem = { viewModel.deletePackingItem(it) },
                                        onDeleteTrip = { viewModel.deleteTrip(it) },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "COLLECTIONS" -> {
                                    CollectionsScreen(
                                        collectionsDetailed = collectionsDetailed,
                                        clothingItems = clothingItems,
                                        outfitsDetailed = outfitsDetailed,
                                        onSaveCollection = { viewModel.saveCollection(it) },
                                        onDeleteCollection = { viewModel.deleteCollection(it) },
                                        onToggleClothingInCollection = { colId, itemId, inCol ->
                                            viewModel.toggleClothingInCollection(colId, itemId, inCol)
                                        },
                                        onToggleOutfitInCollection = { colId, outfitId, inCol ->
                                            viewModel.toggleOutfitInCollection(colId, outfitId, inCol)
                                        },
                                        onBack = { activeSubScreen = null }
                                    )
                                }
                                "PRIVACY" -> {
                                    PrivacyPolicyScreen(
                                        onBack = { activeSubScreen = null },
                                        onOpenDeleteAccountPage = { activeSubScreen = "DELETION" },
                                        onShowMessage = { viewModel.showMessage(it) }
                                    )
                                }
                                "TERMS" -> {
                                    TermsAndConditionsScreen(
                                        onBack = { activeSubScreen = null },
                                        onShowMessage = { viewModel.showMessage(it) }
                                    )
                                }
                                "DELETION" -> {
                                    DataAndAccountDeletionScreen(
                                        isSignedIn = true,
                                        userEmail = firebaseUser.email,
                                        isBusy = isAccountBusy,
                                        onBack = { activeSubScreen = null },
                                        onDeleteDataOnly = { triggerDeleteDataOnly() },
                                        onDeleteAccountPermanently = { triggerDeleteAccountPermanently() },
                                        onShowMessage = { viewModel.showMessage(it) }
                                    )
                                }
                                else -> {
                                    when (currentMainTab) {
                                        MainNavSection.HOME -> {
                                            HomeScreen(
                                                userProfile = userProfile,
                                                appPreferences = appPreferences,
                                                clothingItems = clothingItems,
                                                outfitsDetailed = outfitsDetailed,
                                                schedules = schedules,
                                                wearHistory = wearHistory,
                                                statistics = statistics,
                                                todayIso = todayIso,
                                                onQuickAddClothing = {
                                                    currentMainTab = MainNavSection.WARDROBE
                                                    triggerAddClothingDialog = true
                                                },
                                                onQuickCreateOutfit = {
                                                    currentMainTab = MainNavSection.OUTFITS
                                                    triggerCreateOutfitDialog = true
                                                },
                                                onNavigateToWardrobe = { currentMainTab = MainNavSection.WARDROBE },
                                                onNavigateToOutfits = { currentMainTab = MainNavSection.OUTFITS },
                                                onNavigateToCalendar = { currentMainTab = MainNavSection.CALENDAR },
                                                onNavigateToSubScreen = { sub -> activeSubScreen = sub },
                                                onOpenGlobalSearch = { showGlobalSearch = true },
                                                onMarkOutfitWornToday = { viewModel.markOutfitWorn(it) },
                                                onClothingItemClick = { clickedItem ->
                                                    itemToInspectFromHome = clickedItem
                                                    currentMainTab = MainNavSection.WARDROBE
                                                },
                                                onOpenNotifications = { showNotificationsDialog = true }
                                            )
                                        }
                                        MainNavSection.WARDROBE -> {
                                            WardrobeScreen(
                                                clothingItems = clothingItems,
                                                wearHistory = wearHistory,
                                                collections = collectionsDetailed,
                                                currencySymbol = appPreferences.currencySymbol,
                                                openAddDialogInitially = triggerAddClothingDialog,
                                                onConsumeInitialAddDialog = { triggerAddClothingDialog = false },
                                                initialInspectItem = itemToInspectFromHome,
                                                onConsumeInitialInspectItem = { itemToInspectFromHome = null },
                                                onSaveClothingItem = { viewModel.saveClothingItem(it) },
                                                onDuplicateClothingItem = { viewModel.duplicateClothingItem(it) },
                                                onToggleFavorite = { viewModel.toggleClothingFavorite(it) },
                                                onToggleArchive = { viewModel.toggleClothingArchive(it) },
                                                onDeleteClothingItem = { viewModel.deleteClothingItem(it) },
                                                onMarkItemWorn = { viewModel.markClothingItemWorn(it) },
                                                onToggleItemInCollection = { colId, itemId, inCol ->
                                                    viewModel.toggleClothingInCollection(colId, itemId, inCol)
                                                },
                                                onImportUriPhoto = { viewModel.importUriPhoto(it) },
                                                onImportCameraFile = { viewModel.importCapturedPhotoFile(it) },
                                                onShowMessage = { viewModel.showMessage(it) },
                                                onNavigateToSubScreen = { sub -> activeSubScreen = sub }
                                            )
                                        }
                                        MainNavSection.OUTFITS -> {
                                            OutfitsScreen(
                                                clothingItems = clothingItems,
                                                outfitsDetailed = outfitsDetailed,
                                                collections = collectionsDetailed,
                                                ruleSuggestions = ruleSuggestions,
                                                selectedSuggestionOccasion = selectedOccasion,
                                                selectedSuggestionSeason = selectedSeason,
                                                suggestionFavoritesOnly = suggestionFavoritesOnly,
                                                openCreatorInitially = triggerCreateOutfitDialog,
                                                onConsumeOpenCreator = { triggerCreateOutfitDialog = false },
                                                onUpdateSuggestionFilters = { occ, sea, fav ->
                                                    viewModel.setSuggestionFilters(occ, sea, fav)
                                                },
                                                onRegenerateSuggestions = { viewModel.regenerateSuggestions() },
                                                onSaveSuggestionAsOutfit = { viewModel.saveRuleSuggestionAsOutfit(it) },
                                                onSaveOutfit = { outfit, links -> viewModel.saveOutfit(outfit, links) },
                                                onDuplicateOutfit = { viewModel.duplicateOutfit(it) },
                                                onToggleOutfitFavorite = { viewModel.toggleOutfitFavorite(it) },
                                                onDeleteOutfit = { viewModel.deleteOutfit(it) },
                                                onMarkOutfitWorn = { viewModel.markOutfitWorn(it) },
                                                onShareOutfitImage = { viewModel.shareOutfitAsImage(it) },
                                                onSaveOutfitImage = { viewModel.saveOutfitImageToDevice(it) },
                                                onToggleOutfitInCollection = { colId, outfitId, inCol ->
                                                    viewModel.toggleOutfitInCollection(colId, outfitId, inCol)
                                                },
                                                onShowMessage = { viewModel.showMessage(it) },
                                                aiBlueprintState = aiBlueprintState,
                                                onRequestAiBlueprint = { mood, occ, weather, colorMatch ->
                                                    aiStylistViewModel.generateAiOutfitBlueprint(
                                                        mood = mood,
                                                        occasion = occ,
                                                        weather = weather,
                                                        colorMatch = colorMatch,
                                                        wardrobeItems = clothingItems
                                                    )
                                                },
                                                onOpenAiStylistChat = { activeSubScreen = "AI_STYLIST" }
                                            )
                                        }
                                        MainNavSection.CALENDAR -> {
                                            CalendarScreen(
                                                outfitsDetailed = outfitsDetailed,
                                                clothingItems = clothingItems,
                                                schedules = schedules,
                                                wearHistory = wearHistory,
                                                todayIso = todayIso,
                                                onScheduleOutfit = { dateIso, outfitId, occ, notes, rec, remOn, remTime, existingId ->
                                                    viewModel.scheduleOutfitForDate(
                                                        dateIso,
                                                        outfitId,
                                                        occ,
                                                        notes,
                                                        rec,
                                                        remOn,
                                                        remTime,
                                                        existingId
                                                    )
                                                },
                                                onDeleteSchedule = { viewModel.deleteSchedule(it) },
                                                onMarkOutfitWorn = { outfit, date, notes ->
                                                    viewModel.markOutfitWorn(outfit, date, notes)
                                                },
                                                onShowMessage = { viewModel.showMessage(it) }
                                            )
                                        }
                                        MainNavSection.PROFILE -> {
                                            ProfileAndSettingsScreen(
                                                userProfile = userProfile,
                                                appPreferences = appPreferences,
                                                reminders = reminders,
                                                wearHistory = wearHistory,
                                                billingState = billingState,
                                                todayIso = todayIso,
                                                signedInDisplayName = firebaseUser.displayName,
                                                signedInEmail = firebaseUser.email,
                                                signedInUid = firebaseUser.uid,
                                                accountState = accountState,
                                                isAccountBusy = isAccountBusy,
                                                onSyncAccountSummary = {
                                                    accountViewModel.syncSummary(
                                                        itemCount = clothingItems.size,
                                                        outfitCount = outfitsDetailed.size,
                                                        onComplete = { res ->
                                                            res.fold(
                                                                onSuccess = { viewModel.showMessage("Synced account summary to Firestore.") },
                                                                onFailure = { err -> viewModel.showMessage("Sync failed: ${err.message}") }
                                                            )
                                                        }
                                                    )
                                                },
                                                onSignOut = {
                                                    signOutWithCredentialClear(credentialManager, scope)
                                                },
                                                onDeleteAccountPermanently = {
                                                    triggerDeleteAccountPermanently()
                                                },
                                                onNavigateToSubScreen = { sub -> activeSubScreen = sub },
                                                onSaveUserProfile = { viewModel.saveUserProfile(it) },
                                                onUpdatePreferences = { viewModel.updateAppPreferences(it) },
                                                onAddCustomReminder = { t, m, type, d, tm ->
                                                    viewModel.saveCustomReminder(t, m, type, d, tm)
                                                },
                                                onToggleReminder = { viewModel.toggleReminder(it) },
                                                onDeleteReminder = { viewModel.deleteReminder(it) },
                                                onExportPdfReport = { viewModel.exportPdfWardrobeReport() },
                                                onExportBackupJson = { viewModel.exportBackupJsonFile() },
                                                onRestoreBackupUri = { viewModel.restoreFromBackupUri(it) },
                                                onClearCache = { viewModel.clearExportCache() },
                                                onDeleteAllPersonalData = { triggerDeleteDataOnly() },
                                                onLaunchSubscriptionPurchase = { act, plan ->
                                                    viewModel.launchSubscriptionPurchase(act, plan)
                                                },
                                                onRestorePurchases = { viewModel.restoreSubscriptionPurchases() },
                                                onShowMessage = { viewModel.showMessage(it) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!useNavRail) {
                        LuxuryBottomNavigationBar(
                            currentSection = currentMainTab,
                            activeSubScreen = activeSubScreen,
                            onSelectSection = { section ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeSubScreen = null
                                currentMainTab = section
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )

                        MovableLuxuryPlusFab(
                            viewportWidth = viewportWidth,
                            viewportHeight = viewportHeight,
                            normX = fabNormX,
                            normY = fabNormY,
                            onPositionCommitted = { newX, newY ->
                                updateFabNormalizedPosition(newX, newY)
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showQuickAddSheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Clean Bottom Sheet Quick Action Menu (Ivory background, rounded top corners, drag handle, max 4 actions, no Close text)
    if (showQuickAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickAddSheet = false },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            tonalElevation = 0.dp,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = MaterialTheme.colorScheme.outline
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "Left" to 0.0f,
                            "Center" to 0.5f,
                            "Right" to 1.0f
                        ).forEach { (label, targetX) ->
                            val isSelected = kotlin.math.abs(fabNormX - targetX) < 0.18f
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        updateFabNormalizedPosition(targetX, 1.0f)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+ $label",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                QuickActionSheetRow(
                    icon = WearlyIcons.Checkroom,
                    title = "Add Clothing Piece",
                    isPrimary = true,
                    testTag = "quick_sheet_add_clothing",
                    onClick = {
                        showQuickAddSheet = false
                        activeSubScreen = null
                        currentMainTab = MainNavSection.WARDROBE
                        triggerAddClothingDialog = true
                    }
                )

                QuickActionSheetRow(
                    icon = WearlyIcons.AutoAwesome,
                    title = "Create Outfit",
                    testTag = "quick_sheet_create_outfit",
                    onClick = {
                        showQuickAddSheet = false
                        activeSubScreen = null
                        currentMainTab = MainNavSection.OUTFITS
                        triggerCreateOutfitDialog = true
                    }
                )

                QuickActionSheetRow(
                    icon = WearlyIcons.AutoAwesome,
                    title = "Consult AI Stylist",
                    testTag = "quick_sheet_ai_stylist",
                    onClick = {
                        showQuickAddSheet = false
                        activeSubScreen = "AI_STYLIST"
                    }
                )

                QuickActionSheetRow(
                    icon = WearlyIcons.CalendarMonth,
                    title = "Schedule Outfit",
                    testTag = "quick_sheet_schedule_calendar",
                    onClick = {
                        showQuickAddSheet = false
                        activeSubScreen = null
                        currentMainTab = MainNavSection.CALENDAR
                    }
                )

                QuickActionSheetRow(
                    icon = WearlyIcons.Luggage,
                    title = "Plan Travel Packing",
                    testTag = "quick_sheet_travel_packing",
                    onClick = {
                        showQuickAddSheet = false
                        activeSubScreen = "PACKING"
                    }
                )
            }
        }
    }

    if (showNotificationsDialog) {
        NotificationsCenterDialog(
            reminders = reminders,
            wearHistory = wearHistory,
            unwornCount = statistics.neverWornItems.size,
            onDismiss = { showNotificationsDialog = false },
            onNavigateToCalendar = {
                activeSubScreen = null
                currentMainTab = MainNavSection.CALENDAR
            },
            onNavigateToAiStylist = { activeSubScreen = "AI_STYLIST" }
        )
    }

    // Global Search Modal
    if (showGlobalSearch) {
        GlobalSearchDialog(
            clothingItems = clothingItems,
            outfitsDetailed = outfitsDetailed,
            collectionsDetailed = collectionsDetailed,
            wishlistItems = wishlistItems,
            schedules = schedules,
            onDismiss = { showGlobalSearch = false },
            onSelectClothingItem = { item ->
                activeSubScreen = null
                itemToInspectFromHome = item
                currentMainTab = MainNavSection.WARDROBE
            },
            onNavigateToSection = { section ->
                when (section) {
                    "OUTFITS" -> {
                        activeSubScreen = null
                        currentMainTab = MainNavSection.OUTFITS
                    }
                    "CALENDAR" -> {
                        activeSubScreen = null
                        currentMainTab = MainNavSection.CALENDAR
                    }
                    "COLLECTIONS" -> activeSubScreen = "COLLECTIONS"
                    "WISHLIST" -> activeSubScreen = "WISHLIST"
                }
            }
        )
    }
}

@Composable
private fun QuickActionSheetRow(
    icon: ImageVector,
    title: String,
    testTag: String,
    onClick: () -> Unit,
    isPrimary: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isPrimary) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        shadowElevation = if (isPrimary) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isPrimary) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MovableLuxuryPlusFab(
    viewportWidth: androidx.compose.ui.unit.Dp,
    viewportHeight: androidx.compose.ui.unit.Dp,
    normX: Float,
    normY: Float,
    onPositionCommitted: (Float, Float) -> Unit,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val navBottomInsetPx = WindowInsets.navigationBars.getBottom(density).toFloat()

    val fabSizeDp = 54.dp
    val sideMarginDp = 16.dp
    val topMarginDp = 16.dp
    val bottomBarReservedDp = 88.dp

    val fabSizePx = with(density) { fabSizeDp.toPx() }
    val minXPx = with(density) { sideMarginDp.toPx() }
    val maxXPx = (with(density) { viewportWidth.toPx() } - fabSizePx - minXPx).coerceAtLeast(minXPx)
    val minYPx = with(density) { topMarginDp.toPx() }
    val maxYPx = (
        with(density) { viewportHeight.toPx() } -
            navBottomInsetPx -
            with(density) { bottomBarReservedDp.toPx() } -
            fabSizePx
        ).coerceAtLeast(minYPx)

    val usableWidthPx = (maxXPx - minXPx).coerceAtLeast(1f)
    val usableHeightPx = (maxYPx - minYPx).coerceAtLeast(1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragXPx by remember { mutableFloatStateOf(minXPx + normX * usableWidthPx) }
    var dragYPx by remember { mutableFloatStateOf(minYPx + normY * usableHeightPx) }

    LaunchedEffect(normX, normY, minXPx, maxXPx, minYPx, maxYPx) {
        if (!isDragging) {
            dragXPx = minXPx + normX.coerceIn(0f, 1f) * usableWidthPx
            dragYPx = minYPx + normY.coerceIn(0f, 1f) * usableHeightPx
        }
    }

    val animatedXPx by animateFloatAsState(
        targetValue = if (isDragging) dragXPx else (minXPx + normX.coerceIn(0f, 1f) * usableWidthPx),
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "MovableFabX"
    )

    val animatedYPx by animateFloatAsState(
        targetValue = if (isDragging) dragYPx else (minYPx + normY.coerceIn(0f, 1f) * usableHeightPx),
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "MovableFabY"
    )

    val fabScale by animateFloatAsState(
        targetValue = if (isDragging) 1.13f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "MovableFabScale"
    )

    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = if (isDragging) 12.dp else 6.dp,
            pressedElevation = 10.dp
        ),
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedXPx.roundToInt(),
                    y = animatedYPx.roundToInt()
                )
            }
            .scale(fabScale)
            .size(fabSizeDp)
            .border(
                width = 1.25.dp,
                color = Color.White.copy(alpha = if (isDragging) 0.75f else 0.38f),
                shape = CircleShape
            )
            .pointerInput(usableWidthPx, usableHeightPx, minXPx, maxXPx, minYPx, maxYPx) {
                detectDragGestures(
                    onDragStart = {
                        isDragging = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDragCancel = {
                        isDragging = false
                    },
                    onDragEnd = {
                        isDragging = false
                        val curNormX = ((dragXPx - minXPx) / usableWidthPx).coerceIn(0f, 1f)
                        val curNormY = ((dragYPx - minYPx) / usableHeightPx).coerceIn(0f, 1f)

                        // Magnetic docking: snap cleanly to Center above bottom bar if dropped near bottom-center,
                        // or snap to Left/Right screen edge at the chosen vertical position
                        val snappedX = when {
                            curNormY > 0.78f && curNormX in 0.28f..0.72f -> 0.5f
                            curNormX < 0.34f -> 0.0f
                            curNormX > 0.66f -> 1.0f
                            else -> 0.5f
                        }
                        val snappedY = if (snappedX == 0.5f && curNormY > 0.78f) 1.0f else curNormY
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPositionCommitted(snappedX, snappedY)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragXPx = (dragXPx + dragAmount.x).coerceIn(minXPx, maxXPx)
                        dragYPx = (dragYPx + dragAmount.y).coerceIn(minYPx, maxYPx)
                    }
                )
            }
            .testTag("main_plus_fab")
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Quick Add Clothing or Outfit (Drag to Move)",
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun LuxuryBottomNavigationBar(
    currentSection: MainNavSection,
    activeSubScreen: String?,
    onSelectSection: (MainNavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 12.dp)
            .testTag("main_bottom_navigation"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 5 equal-width tabs bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 0.dp,
            shadowElevation = 6.dp,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainNavSection.entries.forEach { section ->
                    val isSelected = activeSubScreen == null && currentSection == section
                    val itemTint = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "NavTabIconScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .clickable { onSelectSection(section) }
                            .testTag(section.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) section.selectedIcon else section.unselectedIcon,
                            contentDescription = section.label,
                            tint = itemTint,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(iconScale)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = section.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = itemTint,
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

@Composable
private fun AppLockAuthGateScreen(
    expectedPin: String,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var enteredPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val canUseBiometric = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val manager = context.getSystemService(BiometricManager::class.java)
            val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            manager?.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
        } else {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        }
    }

    fun launchBiometricPrompt() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val executor = ContextCompat.getMainExecutor(context)
        val builder = BiometricPrompt.Builder(context)
            .setTitle("Unlock Wearly")
            .setSubtitle("Authenticate to access your private digital wardrobe")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            builder.setNegativeButton("Use Passcode", executor) { _, _ -> }
        }
        builder.build().authenticate(
            CancellationSignal(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    errorText = errString.toString()
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Wearly App Lock",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Wearly Private Atelier",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Authenticate with Android Biometrics or enter your passcode.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (canUseBiometric) {
                Button(
                    onClick = { launchBiometricPrompt() },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(WearlyIcons.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock with Device Biometrics", maxLines = 1, softWrap = false)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
            OutlinedTextField(
                value = enteredPin,
                onValueChange = {
                    enteredPin = it
                    errorText = null
                },
                label = { Text("Wearly Passcode") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    if (enteredPin == expectedPin) {
                        onUnlocked()
                    } else {
                        errorText = "Incorrect passcode. Please try again."
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Unlock with Passcode", maxLines = 1, softWrap = false)
            }
        }
    }
}
