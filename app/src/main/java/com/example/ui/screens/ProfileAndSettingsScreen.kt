package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.billing.BillingUiState
import com.example.billing.WearlyBillingManager
import com.example.billing.WearlyPlanOffer
import com.example.data.local.*
import com.example.data.remote.CloudUiState
import com.example.data.remote.UserAccount
import com.example.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndSettingsScreen(
    userProfile: UserProfile,
    appPreferences: AppPreferences,
    reminders: List<Reminder>,
    wearHistory: List<WearHistory>,
    billingState: BillingUiState,
    todayIso: String,
    signedInDisplayName: String?,
    signedInEmail: String?,
    signedInUid: String,
    accountState: CloudUiState<UserAccount?>,
    isAccountBusy: Boolean,
    onSyncAccountSummary: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountPermanently: () -> Unit,
    onNavigateToSubScreen: (String) -> Unit,
    onSaveUserProfile: (UserProfile) -> Unit,
    onUpdatePreferences: (AppPreferences) -> Unit,
    onAddCustomReminder: (String, String, String, String, String) -> Unit,
    onToggleReminder: (Reminder) -> Unit,
    onDeleteReminder: (Reminder) -> Unit,
    onExportPdfReport: () -> Unit,
    onExportBackupJson: () -> Unit,
    onRestoreBackupUri: (Uri) -> Unit,
    onClearCache: () -> Unit,
    onDeleteAllPersonalData: () -> Unit,
    onLaunchSubscriptionPurchase: (Activity, WearlyPlanOffer) -> Unit,
    onRestorePurchases: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showWearlyProDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showAppLockPinDialog by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showMoreDataOptions by remember { mutableStateOf(false) }
    var showMoreAccountOptions by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var legalModalType by remember { mutableStateOf<String?>(null) } // ABOUT, HELP

    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onRestoreBackupUri(uri)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onShowMessage("Notification permission granted for Wearly reminders.")
        } else {
            onShowMessage("Notification permission not granted. You can enable it in Android Settings.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_settings_list"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_wearly_app_logo),
                    contentDescription = "Wearly App Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profile & Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = signedInEmail?.takeIf { it.isNotBlank() } ?: "Private Digital Wardrobe",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 0. Authenticated Google Account, Cloud Sync, Sign Out & Account Controls
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                                text = signedInDisplayName?.takeIf { it.isNotBlank() } ?: "Wearly Member",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (accountState is CloudUiState.Loading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WearlySkeletonBox(modifier = Modifier.width(72.dp).height(10.dp))
                                    Text(
                                        text = "Connecting account...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                val syncStatusText = when (accountState) {
                                    is CloudUiState.Error -> "Cloud sync ready"
                                    is CloudUiState.Success -> {
                                        val acc = accountState.data
                                        if (acc != null) {
                                            "${acc.wardrobeItemCount} pieces • ${acc.outfitCount} outfits synced"
                                        } else {
                                            "Cloud account active"
                                        }
                                    }
                                    else -> "Cloud account active"
                                }
                                Text(
                                    text = syncStatusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        TextButton(
                            onClick = onSignOut,
                            enabled = !isAccountBusy,
                            modifier = Modifier.testTag("sign_out_btn")
                        ) {
                            Text("Sign Out", maxLines = 1, softWrap = false)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onSyncAccountSummary,
                            enabled = !isAccountBusy,
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("sync_cloud_account_btn")
                        ) {
                            Text("Sync Cloud", maxLines = 1, softWrap = false)
                        }
                        TextButton(
                            onClick = { showMoreAccountOptions = !showMoreAccountOptions },
                            modifier = Modifier.testTag("account_more_options_toggle")
                        ) {
                            Text(
                                text = if (showMoreAccountOptions) "Hide Options" else "More Account Options",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (showMoreAccountOptions) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onNavigateToSubScreen("DELETION") },
                                enabled = !isAccountBusy,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("account_deletion_center_btn")
                            ) {
                                Text("Data & Account Center", maxLines = 1, softWrap = false)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = { showDeleteAllConfirm = true },
                                    enabled = !isAccountBusy,
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("delete_data_only_btn")
                                ) {
                                    Text("Delete Data", maxLines = 1, softWrap = false)
                                }
                                TextButton(
                                    onClick = { showDeleteAccountConfirm = true },
                                    enabled = !isAccountBusy,
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("delete_account_btn")
                                ) {
                                    Text("Delete Account", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 0b. Wardrobe Tools (Statistics, Collections, Wishlist, Travel Packing)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Wardrobe Tools",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureQuickCard(
                            icon = WearlyIcons.Insights,
                            label = "Statistics",
                            onClick = { onNavigateToSubScreen("STATISTICS") },
                            testTag = "profile_nav_statistics",
                            modifier = Modifier.weight(1f)
                        )
                        FeatureQuickCard(
                            icon = WearlyIcons.Checkroom,
                            label = "Collections",
                            onClick = { onNavigateToSubScreen("COLLECTIONS") },
                            testTag = "profile_nav_collections",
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
                            testTag = "profile_nav_wishlist",
                            modifier = Modifier.weight(1f)
                        )
                        FeatureQuickCard(
                            icon = WearlyIcons.Luggage,
                            label = "Travel Packing",
                            onClick = { onNavigateToSubScreen("PACKING") },
                            testTag = "profile_nav_packing",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 1. Wearly Pro Subscription Banner & Management
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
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
                                text = if (billingState.isWearlyProActive) "WEARLY PRO • ACTIVE" else "UPGRADE AVAILABLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Wearly Pro",
                                style = MaterialTheme.typography.headlineMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = billingState.activePlanId,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Unlimited wardrobe items, unlimited saved outfits & collections, AI stylist blueprints, travel packing studio, and PDF reports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showWearlyProDialog = true },
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("manage_wearly_pro_btn")
                        ) {
                            Text(
                                text = if (billingState.isWearlyProActive) "Manage Pro" else "View Pro Plans",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = onRestorePurchases,
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("restore_purchases_btn")
                        ) {
                            Text(
                                text = "Restore Purchases",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Size & Personal Style Profile
        item {
            EditorialSectionHeader(
                overline = "PERSONAL FASHION PROFILE",
                title = "Sizes & Style DNA",
                actionLabel = "Edit",
                onActionClick = { showEditProfileDialog = true }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileDetailLine("Name & Persona", "${userProfile.displayName.ifBlank { "Wearly Stylist" }} • ${userProfile.stylePersona}")
                    ProfileDetailLine("Top / Bottom / Outer", "${userProfile.topSize} / ${userProfile.bottomSize} / ${userProfile.outerwearSize}")
                    ProfileDetailLine("Dress & Shoe Size", "${userProfile.dressSize} • Shoe: ${userProfile.shoeSize}")
                    ProfileDetailLine("Favorite Colors", userProfile.favoriteColors)
                    ProfileDetailLine("Preferred Styles", userProfile.preferredStyles)
                    if (userProfile.favoriteBrands.isNotBlank()) {
                        ProfileDetailLine("Favorite Brands", userProfile.favoriteBrands)
                    }
                    ProfileDetailLine("Preferred Occasions", userProfile.preferredOccasions)
                    ProfileDetailLine("Clothing Preferences", userProfile.clothingPreferences)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Private Measurements (Local)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                onUpdatePreferences(
                                    appPreferences.copy(
                                        privateMeasurementsHidden = !appPreferences.privateMeasurementsHidden
                                    )
                                )
                            }
                        ) {
                            Text(if (appPreferences.privateMeasurementsHidden) "Show" else "Mask", maxLines = 1, softWrap = false)
                        }
                    }

                    if (appPreferences.privateMeasurementsHidden) {
                        Text(
                            text = "••• Personal body measurements masked for privacy •••",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val unit = appPreferences.measurementUnit
                        val hasAny = listOf(
                            userProfile.heightMeasurement,
                            userProfile.chestMeasurement,
                            userProfile.waistMeasurement,
                            userProfile.hipsMeasurement,
                            userProfile.inseamMeasurement
                        ).any { it.isNotBlank() }

                        if (!hasAny) {
                            Text(
                                text = "Optional personal measurements not set. Tap 'Edit' to record locally.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            ProfileDetailLine(
                                "Height / Chest / Waist",
                                "${userProfile.heightMeasurement.ifBlank { "-" }} / ${userProfile.chestMeasurement.ifBlank { "-" }} / ${userProfile.waistMeasurement.ifBlank { "-" }} $unit"
                            )
                            ProfileDetailLine(
                                "Hips / Inseam",
                                "${userProfile.hipsMeasurement.ifBlank { "-" }} / ${userProfile.inseamMeasurement.ifBlank { "-" }} $unit"
                            )
                        }
                    }
                }
            }
        }

        // 4. Theme, Accent Palette, Currency, Units & Language (Clean card, scrollable rows, color dots)
        item {
            EditorialSectionHeader(
                overline = "DISPLAY & LOCALIZATION",
                title = "Theme, Currency & Units"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("SYSTEM" to "System Default", "LIGHT" to "Light Ivory", "DARK" to "Dark Obsidian").forEach { (code, label) ->
                                LuxuryChip(
                                    label = label,
                                    selected = appPreferences.themeMode == code,
                                    onClick = { onUpdatePreferences(appPreferences.copy(themeMode = code)) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Accent Palette", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val palettes = listOf(
                                Triple("CHAMPAGNE", "Champagne Gold", Color(0xFFC9A66B)),
                                Triple("BEIGE", "Soft Beige", Color(0xFFB5935A)),
                                Triple("LAVENDER", "Muted Lavender", Color(0xFF9C8AA5)),
                                Triple("NOIR", "Noir Charcoal", Color(0xFF1A1A1A))
                            )
                            palettes.forEach { (code, label, dotColor) ->
                                val currentCode = appPreferences.accentPalette.uppercase()
                                val isSelected = currentCode == code ||
                                    (code == "CHAMPAGNE" && currentCode !in listOf("BEIGE", "LAVENDER", "NOIR"))
                                LuxuryChip(
                                    label = label,
                                    selected = isSelected,
                                    leadingDotColor = dotColor,
                                    onClick = { onUpdatePreferences(appPreferences.copy(accentPalette = code)) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Currency", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "USD" to "$",
                                "EUR" to "€",
                                "GBP" to "£",
                                "JPY" to "¥",
                                "INR" to "₹",
                                "CAD" to "C$",
                                "AUD" to "A$"
                            ).forEach { (code, symbol) ->
                                LuxuryChip(
                                    label = "$code ($symbol)",
                                    selected = appPreferences.currencyCode == code,
                                    onClick = {
                                        onUpdatePreferences(
                                            appPreferences.copy(
                                                currencyCode = code,
                                                currencySymbol = symbol
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Measurement Units", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("CM" to "Centimeters (CM)", "IN" to "Inches (IN)").forEach { (u, label) ->
                                LuxuryChip(
                                    label = label,
                                    selected = appPreferences.measurementUnit == u,
                                    onClick = { onUpdatePreferences(appPreferences.copy(measurementUnit = u)) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Language", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("English", "Français", "Italiano", "Español").forEach { lang ->
                                LuxuryChip(
                                    label = lang,
                                    selected = appPreferences.languageLabel == lang,
                                    onClick = { onUpdatePreferences(appPreferences.copy(languageLabel = lang)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Reminders and Notifications
        item {
            EditorialSectionHeader(
                overline = "NOTIFICATIONS & SCHEDULE",
                title = "Reminders",
                actionLabel = "+ Reminder",
                onActionClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    showAddReminderDialog = true
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationToggleRow(
                        label = "Tomorrow's Planned Outfit",
                        checked = appPreferences.notifyTomorrowOutfit,
                        onCheckedChange = { onUpdatePreferences(appPreferences.copy(notifyTomorrowOutfit = it)) }
                    )
                    NotificationToggleRow(
                        label = "Upcoming Event Outfit",
                        checked = appPreferences.notifyUpcomingEvents,
                        onCheckedChange = { onUpdatePreferences(appPreferences.copy(notifyUpcomingEvents = it)) }
                    )
                    NotificationToggleRow(
                        label = "Travel Packing Reminders",
                        checked = appPreferences.notifyPacking,
                        onCheckedChange = { onUpdatePreferences(appPreferences.copy(notifyPacking = it)) }
                    )
                    NotificationToggleRow(
                        label = "Shopping Wishlist Reminders",
                        checked = appPreferences.notifyWishlist,
                        onCheckedChange = { onUpdatePreferences(appPreferences.copy(notifyWishlist = it)) }
                    )
                    NotificationToggleRow(
                        label = "Wardrobe Organization Reminders",
                        checked = appPreferences.notifyWardrobeOrganization,
                        onCheckedChange = { onUpdatePreferences(appPreferences.copy(notifyWardrobeOrganization = it)) }
                    )

                    if (reminders.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Text("Custom Scheduled Reminders", style = MaterialTheme.typography.titleSmall)
                        reminders.forEach { rem ->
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
                                        text = rem.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rem.targetDateIso} at ${rem.targetTime} • ${rem.message}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = rem.isEnabled,
                                    onCheckedChange = { onToggleReminder(rem) }
                                )
                                IconButton(
                                    onClick = { onDeleteReminder(rem) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete Reminder", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Backup, Export, Sharing & Privacy Security
        item {
            EditorialSectionHeader(
                overline = "DATA SOVEREIGNTY & SECURITY",
                title = "Backup, Export & Lock"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                            Text("App Lock Passcode", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Require PIN authentication when opening Wearly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = appPreferences.appLockEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showAppLockPinDialog = true
                                } else {
                                    onUpdatePreferences(appPreferences.copy(appLockEnabled = false, appLockPin = ""))
                                }
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onExportBackupJson,
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("backup_json_btn")
                        ) {
                            Text("Backup JSON", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(
                            onClick = { showMoreDataOptions = !showMoreDataOptions },
                            modifier = Modifier.testTag("more_data_options_toggle")
                        ) {
                            Text(
                                text = if (showMoreDataOptions) "Hide Export Options" else "More Export & Reset",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (showMoreDataOptions) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    restoreFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("restore_json_btn")
                            ) {
                                Text("Restore Backup (JSON)", maxLines = 1, softWrap = false)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onExportPdfReport,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("PDF Report", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val csvText = buildString {
                                            appendLine("Date,Title,Occasion,Notes")
                                            wearHistory.forEach {
                                                appendLine("${it.dateIso},\"${it.title}\",\"${it.occasion}\",\"${it.notes}\"")
                                            }
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_TEXT, csvText)
                                            putExtra(Intent.EXTRA_SUBJECT, "Wearly Outfit Wear History Export")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Export Outfit Wear History"))
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("Export CSV", maxLines = 1, softWrap = false)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onClearCache,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("Clear Cache", maxLines = 1, softWrap = false)
                                }
                                TextButton(
                                    onClick = { showDeleteAllConfirm = true },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("delete_all_personal_data_btn")
                                ) {
                                    Text("Delete All Data", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. About, Legal & Support
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsInfoLink("About Wearly") { legalModalType = "ABOUT" }
                    SettingsInfoLink("Rate & Send Feedback") { showFeedbackDialog = true }
                    SettingsInfoLink("Privacy Policy") { onNavigateToSubScreen("PRIVACY") }
                    SettingsInfoLink("Terms & Conditions") { onNavigateToSubScreen("TERMS") }
                    SettingsInfoLink("Data & Account Deletion") { onNavigateToSubScreen("DELETION") }
                    SettingsInfoLink("Help & Support") { legalModalType = "HELP" }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wearly • Version 4.0 • gadgetexplorerpro@gmail.com",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // Edit Personal Style & Size Profile Dialog
    if (showEditProfileDialog) {
        EditUserProfileDialog(
            initialProfile = userProfile,
            unit = appPreferences.measurementUnit,
            onDismiss = { showEditProfileDialog = false },
            onSave = {
                onSaveUserProfile(it)
                showEditProfileDialog = false
            }
        )
    }

    // Wearly Pro Subscription Modal
    if (showWearlyProDialog) {
        WearlyProSubscriptionDialog(
            billingState = billingState,
            onDismiss = { showWearlyProDialog = false },
            onPurchasePlan = { plan ->
                if (activity != null) {
                    onLaunchSubscriptionPurchase(activity, plan)
                } else {
                    onShowMessage("Activity context required for Google Play Billing.")
                }
            },
            onRestorePurchases = onRestorePurchases
        )
    }

    // Add Custom Reminder Dialog
    if (showAddReminderDialog) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        val type = "CUSTOM"
        var dateIso by remember { mutableStateOf(todayIso) }
        var time by remember { mutableStateOf("08:30") }

        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = { Text("Create Wardrobe Reminder", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Reminder Title *") },
                        placeholder = { Text("e.g., Seasonal Closet Audit") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Reminder Details") },
                        placeholder = { Text("e.g., Rotate winter coats and knitwear") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateIso,
                            onValueChange = { dateIso = it },
                            label = { Text("Date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = time,
                            onValueChange = { time = it },
                            label = { Text("Time (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        onAddCustomReminder(
                            title.trim(),
                            message.trim().ifBlank { "Wearly Wardrobe Reminder" },
                            type,
                            dateIso.trim(),
                            time.trim()
                        )
                        showAddReminderDialog = false
                    }
                ) {
                    Text("Schedule", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddReminderDialog = false }) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    // Set App Lock PIN Dialog
    if (showAppLockPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAppLockPinDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = { Text("Enable App Lock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Set a 4-digit passcode to protect your wardrobe and personal measurements on startup.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 6) pinInput = it },
                        label = { Text("Passcode (4-6 digits)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length < 4) {
                            onShowMessage("Please enter at least 4 characters.")
                            return@Button
                        }
                        onUpdatePreferences(
                            appPreferences.copy(
                                appLockEnabled = true,
                                appLockPin = pinInput
                            )
                        )
                        showAppLockPinDialog = false
                        onShowMessage("App Lock enabled.")
                    }
                ) {
                    Text("Enable Lock", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAppLockPinDialog = false }) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showDeleteAllConfirm) {
        ConfirmDeletionDialog(
            title = "Delete All Personal Data?",
            message = "This will permanently erase all clothing items, photos, saved outfits, calendar plans, wear history, wishlist items, trips, personal measurements, and cloud sync records. Your Wearly login account remains active.",
            confirmButtonText = "Erase Data",
            onConfirm = onDeleteAllPersonalData,
            onDismiss = { showDeleteAllConfirm = false }
        )
    }

    if (showDeleteAccountConfirm) {
        ConfirmDeletionDialog(
            title = "Permanently Delete Account?",
            message = "This will erase all wardrobe data, photos, and cloud records, and permanently delete your Wearly Google login account. This cannot be undone.",
            confirmButtonText = "Delete Account",
            onConfirm = onDeleteAccountPermanently,
            onDismiss = { showDeleteAccountConfirm = false }
        )
    }

    legalModalType?.let { type ->
        AlertDialog(
            onDismissRequest = { legalModalType = null },
            containerColor = MaterialTheme.colorScheme.background,
            title = {
                Text(
                    text = if (type == "HELP") "Help & Support" else "About",
                    maxLines = 1,
                    softWrap = false
                )
            },
            text = {
                if (type == "ABOUT") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Wearly",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Version 4.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Support: gadgetexplorerpro@gmail.com",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    legalModalType = null
                                    onNavigateToSubScreen("PRIVACY")
                                },
                                modifier = Modifier.testTag("about_privacy_policy_link")
                            ) {
                                Text("Privacy Policy", maxLines = 1, softWrap = false)
                            }
                            TextButton(
                                onClick = {
                                    legalModalType = null
                                    onNavigateToSubScreen("TERMS")
                                },
                                modifier = Modifier.testTag("about_terms_link")
                            ) {
                                Text("Terms & Conditions", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Add garments via Camera or Photo Picker in the Closet tab, build outfits in Create, consult your AI Stylist, schedule looks in Plan, and export backups in Profile.\n\nSupport: gadgetexplorerpro@gmail.com",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = { legalModalType = null }) {
                    Text("Close", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showFeedbackDialog) {
        WearlyFeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmitted = { message -> onShowMessage(message) }
        )
    }
}

@Composable
private fun ProfileDetailLine(label: String, value: String) {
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
            modifier = Modifier
                .weight(0.9f)
                .padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.1f)
        )
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsInfoLink(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditUserProfileDialog(
    initialProfile: UserProfile,
    unit: String,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var displayName by remember { mutableStateOf(initialProfile.displayName) }
    var stylePersona by remember { mutableStateOf(initialProfile.stylePersona) }
    var topSize by remember { mutableStateOf(initialProfile.topSize) }
    var bottomSize by remember { mutableStateOf(initialProfile.bottomSize) }
    var outerwearSize by remember { mutableStateOf(initialProfile.outerwearSize) }
    var dressSize by remember { mutableStateOf(initialProfile.dressSize) }
    var shoeSize by remember { mutableStateOf(initialProfile.shoeSize) }
    var favoriteColors by remember { mutableStateOf(initialProfile.favoriteColors) }
    var preferredStyles by remember { mutableStateOf(initialProfile.preferredStyles) }
    var favoriteBrands by remember { mutableStateOf(initialProfile.favoriteBrands) }
    var preferredOccasions by remember { mutableStateOf(initialProfile.preferredOccasions) }
    var clothingPreferences by remember { mutableStateOf(initialProfile.clothingPreferences) }
    var height by remember { mutableStateOf(initialProfile.heightMeasurement) }
    var chest by remember { mutableStateOf(initialProfile.chestMeasurement) }
    var waist by remember { mutableStateOf(initialProfile.waistMeasurement) }
    var hips by remember { mutableStateOf(initialProfile.hipsMeasurement) }
    var inseam by remember { mutableStateOf(initialProfile.inseamMeasurement) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Personal Style & Size Profile",
                    style = MaterialTheme.typography.headlineSmall
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stylePersona,
                        onValueChange = { stylePersona = it },
                        label = { Text("Style Persona") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = topSize,
                            onValueChange = { topSize = it },
                            label = { Text("Top Size") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bottomSize,
                            onValueChange = { bottomSize = it },
                            label = { Text("Bottom Size") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = outerwearSize,
                            onValueChange = { outerwearSize = it },
                            label = { Text("Outerwear") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dressSize,
                            onValueChange = { dressSize = it },
                            label = { Text("Dress Size") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = shoeSize,
                        onValueChange = { shoeSize = it },
                        label = { Text("Shoe Size") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = favoriteColors,
                        onValueChange = { favoriteColors = it },
                        label = { Text("Favorite Colors") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = preferredStyles,
                        onValueChange = { preferredStyles = it },
                        label = { Text("Preferred Clothing Styles") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = favoriteBrands,
                        onValueChange = { favoriteBrands = it },
                        label = { Text("Favorite Brands") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = preferredOccasions,
                        onValueChange = { preferredOccasions = it },
                        label = { Text("Preferred Occasions") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clothingPreferences,
                        onValueChange = { clothingPreferences = it },
                        label = { Text("Clothing Preferences") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Optional Private Body Measurements ($unit)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("Height") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = chest,
                            onValueChange = { chest = it },
                            label = { Text("Chest") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = waist,
                            onValueChange = { waist = it },
                            label = { Text("Waist") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hips,
                            onValueChange = { hips = it },
                            label = { Text("Hips") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = inseam,
                            onValueChange = { inseam = it },
                            label = { Text("Inseam") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    TextButton(
                        onClick = {
                            height = ""
                            chest = ""
                            waist = ""
                            hips = ""
                            inseam = ""
                        }
                    ) {
                        Text("Clear All Private Measurements", maxLines = 1, softWrap = false)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            onSave(
                                initialProfile.copy(
                                    displayName = displayName.trim(),
                                    stylePersona = stylePersona.trim(),
                                    topSize = topSize.trim(),
                                    bottomSize = bottomSize.trim(),
                                    outerwearSize = outerwearSize.trim(),
                                    dressSize = dressSize.trim(),
                                    shoeSize = shoeSize.trim(),
                                    favoriteColors = favoriteColors.trim(),
                                    preferredStyles = preferredStyles.trim(),
                                    favoriteBrands = favoriteBrands.trim(),
                                    preferredOccasions = preferredOccasions.trim(),
                                    clothingPreferences = clothingPreferences.trim(),
                                    heightMeasurement = height.trim(),
                                    chestMeasurement = chest.trim(),
                                    waistMeasurement = waist.trim(),
                                    hipsMeasurement = hips.trim(),
                                    inseamMeasurement = inseam.trim()
                                )
                            )
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save Profile", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun WearlyProSubscriptionDialog(
    billingState: BillingUiState,
    onDismiss: () -> Unit,
    onPurchasePlan: (WearlyPlanOffer) -> Unit,
    onRestorePurchases: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WEARLY PRO MEMBERSHIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Wearly Pro Plans",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("FREE VERSION vs WEARLY PRO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("• Free: Up to ${WearlyBillingManager.FREE_MAX_CLOTHING_ITEMS} clothing items & ${WearlyBillingManager.FREE_MAX_OUTFITS} outfits", style = MaterialTheme.typography.bodySmall)
                            Text("• Wearly Pro: Unlimited wardrobe items, outfits & collections", style = MaterialTheme.typography.bodySmall)
                            Text("• Wearly Pro: AI stylist blueprints, statistics, travel packing planner, PDF reports & backup", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    billingState.availablePlans.forEach { offer ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = offer.formattedPrice,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = offer.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onPurchasePlan(offer) },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                ) {
                                    Text(
                                        text = "Subscribe (${offer.billingCycle})",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Verification Status: ${billingState.statusMessage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = onRestorePurchases,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restore Purchases", maxLines = 1, softWrap = false)
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.small,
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
