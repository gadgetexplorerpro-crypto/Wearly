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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.viewmodel.WearlyAccountViewModel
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
    WARDROBE("WARDROBE", "Wardrobe", WearlyIcons.CheckroomFilled, WearlyIcons.Checkroom, "nav_tab_wardrobe"),
    OUTFITS("OUTFITS", "Outfits", WearlyIcons.AutoAwesomeFilled, WearlyIcons.AutoAwesome, "nav_tab_outfits"),
    CALENDAR("CALENDAR", "Calendar", WearlyIcons.CalendarMonthFilled, WearlyIcons.CalendarMonth, "nav_tab_calendar"),
    PROFILE("PROFILE", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

            DisposableEffect(resolvedDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (resolvedDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (resolvedDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose {}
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
                            firebaseUser = user
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WearlyAppRoot(
    viewModel: WearlyViewModel,
    accountViewModel: WearlyAccountViewModel,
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

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }
    }

    var currentMainTab by rememberSaveable { mutableStateOf(MainNavSection.HOME) }
    var activeSubScreen by rememberSaveable { mutableStateOf<String?>(null) } // STATISTICS, WISHLIST, PACKING, COLLECTIONS
    var showGlobalSearch by rememberSaveable { mutableStateOf(false) }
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
    var githubBaseUrl by remember { mutableStateOf(WearlyLegalConfig.getGithubBaseUrl(context)) }
    val accountState by accountViewModel.accountState.collectAsStateWithLifecycle()
    val isAccountBusy by accountViewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(firebaseUser.uid) {
        accountViewModel.ensureInitialized(
            displayName = firebaseUser.displayName ?: userProfile.displayName,
            email = firebaseUser.email,
            photoUrl = firebaseUser.photoUrl?.toString(),
            wardrobeCount = clothingItems.size,
            outfitCount = outfitsDetailed.size,
            githubBaseUrl = githubBaseUrl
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
                    MainNavSection.entries.forEach { section ->
                        val isSelected = activeSubScreen == null && currentMainTab == section
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = {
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
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    if (activeSubScreen == null && currentMainTab in listOf(MainNavSection.HOME, MainNavSection.WARDROBE, MainNavSection.OUTFITS)) {
                        FloatingActionButton(
                            onClick = { showQuickAddSheet = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("main_plus_fab")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Quick Add Clothing or Outfit"
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.testTag("main_bottom_navigation")
                        ) {
                            MainNavSection.entries.forEach { section ->
                                val isSelected = activeSubScreen == null && currentMainTab == section
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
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
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        when (activeSubScreen) {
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
                                    githubBaseUrl = githubBaseUrl,
                                    onBack = { activeSubScreen = null },
                                    onOpenDeleteAccountPage = { activeSubScreen = "DELETION" },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )
                            }
                            "TERMS" -> {
                                TermsAndConditionsScreen(
                                    githubBaseUrl = githubBaseUrl,
                                    onBack = { activeSubScreen = null },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )
                            }
                            "DELETION" -> {
                                DataAndAccountDeletionScreen(
                                    githubBaseUrl = githubBaseUrl,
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
                                            }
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
                                            onShowMessage = { viewModel.showMessage(it) }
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
                                            onShowMessage = { viewModel.showMessage(it) }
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
                                            githubBaseUrl = githubBaseUrl,
                                            onUpdateGithubBaseUrl = { rawUrl ->
                                                val saved = WearlyLegalConfig.saveGithubBaseUrl(context, rawUrl)
                                                githubBaseUrl = saved
                                                accountViewModel.syncSummary(
                                                    itemCount = clothingItems.size,
                                                    outfitCount = outfitsDetailed.size,
                                                    githubBaseUrl = saved,
                                                    onComplete = {}
                                                )
                                            },
                                            onSyncAccountSummary = {
                                                accountViewModel.syncSummary(
                                                    itemCount = clothingItems.size,
                                                    outfitCount = outfitsDetailed.size,
                                                    githubBaseUrl = githubBaseUrl,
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
            }
        }
    }

    // Prominent (+) Quick Action Sheet
    if (showQuickAddSheet) {
        AlertDialog(
            onDismissRequest = { showQuickAddSheet = false },
            title = { Text("Wearly Quick Action", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            showQuickAddSheet = false
                            activeSubScreen = null
                            currentMainTab = MainNavSection.WARDROBE
                            triggerAddClothingDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_sheet_add_clothing")
                    ) {
                        Icon(WearlyIcons.Checkroom, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Clothing Piece")
                    }
                    FilledTonalButton(
                        onClick = {
                            showQuickAddSheet = false
                            activeSubScreen = null
                            currentMainTab = MainNavSection.OUTFITS
                            triggerCreateOutfitDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_sheet_create_outfit")
                    ) {
                        Icon(WearlyIcons.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Outfit in Studio")
                    }
                    OutlinedButton(
                        onClick = {
                            showQuickAddSheet = false
                            activeSubScreen = null
                            currentMainTab = MainNavSection.CALENDAR
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(WearlyIcons.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Schedule Outfit on Calendar")
                    }
                    OutlinedButton(
                        onClick = {
                            showQuickAddSheet = false
                            activeSubScreen = "PACKING"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(WearlyIcons.Luggage, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Plan Travel Packing List")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickAddSheet = false }) {
                    Text("Close")
                }
            }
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
                .padding(32.dp)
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
            Text(
                text = "Authenticate with Android Biometrics or enter your passcode.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (canUseBiometric) {
                Button(
                    onClick = { launchBiometricPrompt() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(WearlyIcons.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock with Device Biometrics")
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
                modifier = Modifier.fillMaxWidth()
            )
            if (errorText != null) {
                Spacer(modifier = Modifier.height(6.dp))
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Unlock with Passcode")
            }
        }
    }
}
