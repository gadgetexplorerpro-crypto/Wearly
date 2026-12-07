package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    githubBaseUrl: String,
    onUpdateGithubBaseUrl: (String) -> Unit,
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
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
                Column {
                    Text(
                        text = "ATELIER PROFILE & PREFERENCES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Profile, Style & Settings",
                        style = MaterialTheme.typography.displaySmall
                    )
                }
            }
        }

        // 0. Authenticated Google Account, Cloud Sync, Sign Out & Account Deletion
        item {
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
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
                                text = "SIGNED-IN WEARLY ACCOUNT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = signedInDisplayName?.takeIf { it.isNotBlank() } ?: "Wearly Member",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = signedInEmail?.takeIf { it.isNotBlank() } ?: "UID: ${signedInUid.take(10)}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            enabled = !isAccountBusy,
                            modifier = Modifier.testTag("sign_out_btn")
                        ) {
                            Text("Sign Out")
                        }
                    }

                    val syncStatusText = when (accountState) {
                        is CloudUiState.Loading -> "Connecting account status..."
                        is CloudUiState.Error -> "Cloud sync note: ${accountState.message}"
                        is CloudUiState.Success -> {
                            val acc = accountState.data
                            if (acc != null) {
                                "Cloud account active • ${acc.wardrobeItemCount} pieces, ${acc.outfitCount} outfits synced"
                            } else {
                                "Initializing cloud account record..."
                            }
                        }
                    }
                    Text(
                        text = syncStatusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSyncAccountSummary,
                            enabled = !isAccountBusy,
                            modifier = Modifier.weight(1f).testTag("sync_cloud_account_btn")
                        ) {
                            Text("Sync Account")
                        }
                        OutlinedButton(
                            onClick = { onNavigateToSubScreen("DELETION") },
                            enabled = !isAccountBusy,
                            modifier = Modifier.weight(1f).testTag("account_deletion_center_btn")
                        ) {
                            Text("Data & Account")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteAllConfirm = true },
                            enabled = !isAccountBusy,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).testTag("delete_data_only_btn")
                        ) {
                            Text("Delete Data Only")
                        }
                        Button(
                            onClick = { showDeleteAccountConfirm = true },
                            enabled = !isAccountBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.weight(1f).testTag("delete_account_btn")
                        ) {
                            Text("Delete Account")
                        }
                    }
                }
            }
        }

        // 1. Wearly Pro Subscription Banner & Management (Section 17)
        item {
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (billingState.isWearlyProActive) "WEARLY PRO • ACTIVE" else "FREEMIUM PLAN • UPGRADE AVAILABLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Wearly Pro",
                                style = MaterialTheme.typography.headlineMedium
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Unlimited wardrobe items, unlimited saved outfits & collections, advanced outfit suggestions, travel packing studio, PDF reports, and full offline backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = billingState.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showWearlyProDialog = true },
                            modifier = Modifier.testTag("manage_wearly_pro_btn")
                        ) {
                            Text(if (billingState.isWearlyProActive) "Manage Wearly Pro" else "View Wearly Pro Plans")
                        }
                        OutlinedButton(
                            onClick = onRestorePurchases,
                            modifier = Modifier.testTag("restore_purchases_btn")
                        ) {
                            Text("Restore Purchases")
                        }
                    }
                }
            }
        }

        // 2. Quick Access to Wardrobe Suites (Statistics, Wishlist, Travel Packing, Collections)
        item {
            EditorialSectionHeader(
                overline = "WARDROBE SUITES",
                title = "Planning & Analytics Tools"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigateToSubScreen("STATISTICS") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(WearlyIcons.Insights, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Statistics")
                }
                OutlinedButton(
                    onClick = { onNavigateToSubScreen("WISHLIST") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(WearlyIcons.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Wishlist")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigateToSubScreen("PACKING") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(WearlyIcons.Luggage, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Travel Packing")
                }
                OutlinedButton(
                    onClick = { onNavigateToSubScreen("COLLECTIONS") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(WearlyIcons.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Collections")
                }
            }
        }

        // 3. Size & Personal Style Profile (Section 13)
        item {
            EditorialSectionHeader(
                overline = "PERSONAL FASHION PROFILE",
                title = "Sizes, Style & Measurements",
                actionLabel = "Edit Profile",
                onActionClick = { showEditProfileDialog = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileDetailLine("Name & Persona", "${userProfile.displayName.ifBlank { "Wearly Stylist" }} • ${userProfile.stylePersona}")
                    ProfileDetailLine("Top / Bottom / Outerwear", "${userProfile.topSize} / ${userProfile.bottomSize} / ${userProfile.outerwearSize}")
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
                            text = "Private Measurements (Stored Locally)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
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
                            Text(if (appPreferences.privateMeasurementsHidden) "Show" else "Mask")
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
                                text = "Optional personal measurements not set. Tap 'Edit Profile' to record locally.",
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

        // 4. Theme, Currency, Language & Measurement Units (Section 18)
        item {
            EditorialSectionHeader(
                overline = "DISPLAY & LOCALIZATION",
                title = "Theme, Currency & Units"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SYSTEM" to "System Default", "LIGHT" to "Light", "DARK" to "Dark").forEach { (code, label) ->
                            FilterChip(
                                selected = appPreferences.themeMode == code,
                                onClick = { onUpdatePreferences(appPreferences.copy(themeMode = code)) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Editorial Accent Palette", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "LAVENDER" to "Muted Lavender",
                            "BEIGE" to "Soft Beige",
                            "NOIR" to "Noir Charcoal"
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = appPreferences.accentPalette == code,
                                onClick = { onUpdatePreferences(appPreferences.copy(accentPalette = code)) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Currency", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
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
                            FilterChip(
                                selected = appPreferences.currencyCode == code,
                                onClick = {
                                    onUpdatePreferences(
                                        appPreferences.copy(
                                            currencyCode = code,
                                            currencySymbol = symbol
                                        )
                                    )
                                },
                                label = { Text("$code ($symbol)") }
                            )
                        }
                    }

                    Text("Measurement Units & Language", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("CM", "IN").forEach { u ->
                            FilterChip(
                                selected = appPreferences.measurementUnit == u,
                                onClick = { onUpdatePreferences(appPreferences.copy(measurementUnit = u)) },
                                label = { Text("Unit: $u") }
                            )
                        }
                        listOf("English", "Français", "Italiano", "Español").forEach { lang ->
                            FilterChip(
                                selected = appPreferences.languageLabel == lang,
                                onClick = { onUpdatePreferences(appPreferences.copy(languageLabel = lang)) },
                                label = { Text(lang) }
                            )
                        }
                    }
                }
            }
        }

        // 5. Reminders and Notifications (Section 14)
        item {
            EditorialSectionHeader(
                overline = "NOTIFICATIONS & SCHEDULE",
                title = "Reminders & Notification Control",
                actionLabel = "+ Custom Reminder",
                onActionClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    showAddReminderDialog = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rem.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${rem.targetDateIso} at ${rem.targetTime} • ${rem.message}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = rem.isEnabled,
                                    onCheckedChange = { onToggleReminder(rem) }
                                )
                                IconButton(onClick = { onDeleteReminder(rem) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete Reminder", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Backup, Export, Sharing & Privacy Security (Sections 16, 18, 20)
        item {
            EditorialSectionHeader(
                overline = "DATA SOVEREIGNTY & SECURITY",
                title = "Backup, Export & App Lock"
            )
            Spacer(modifier = Modifier.height(8.dp))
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
                            Text("App Lock Passcode Protection", style = MaterialTheme.typography.titleSmall)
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

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportBackupJson,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_json_btn")
                        ) {
                            Icon(WearlyIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Backup (.json)")
                        }
                        OutlinedButton(
                            onClick = {
                                restoreFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_json_btn")
                        ) {
                            Icon(WearlyIcons.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore Backup")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportPdfReport,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(WearlyIcons.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF Wardrobe Report")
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
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(WearlyIcons.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Wear History")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear Export Cache")
                        }
                        OutlinedButton(
                            onClick = { showDeleteAllConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("delete_all_personal_data_btn")
                        ) {
                            Text("Delete All Data")
                        }
                    }
                }
            }
        }

        // 7. Legal Pages, GitHub Play Console URLs, Help & About
        item {
            GithubLegalUrlsSectionCard(
                githubBaseUrl = githubBaseUrl,
                onUpdateGithubBaseUrl = onUpdateGithubBaseUrl,
                onOpenPrivacyScreen = { onNavigateToSubScreen("PRIVACY") },
                onOpenTermsScreen = { onNavigateToSubScreen("TERMS") },
                onOpenDeletionScreen = { onNavigateToSubScreen("DELETION") },
                onShowMessage = onShowMessage
            )
        }

        item {
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsInfoLink("Help & Support Guide") { legalModalType = "HELP" }
                    SettingsInfoLink("About Wearly") { legalModalType = "ABOUT" }
                    SettingsInfoLink("Privacy Policy (Full Page)") { onNavigateToSubScreen("PRIVACY") }
                    SettingsInfoLink("Terms and Conditions (Full Page)") { onNavigateToSubScreen("TERMS") }
                    SettingsInfoLink("Delete Account & Delete Data") { onNavigateToSubScreen("DELETION") }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wearly — Digital Wardrobe & Outfit Planner • Version 1.0.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

    // Wearly Pro Subscription Modal (Section 17)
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
        var type by remember { mutableStateOf("CUSTOM") }
        var dateIso by remember { mutableStateOf(todayIso) }
        var time by remember { mutableStateOf("08:30") }

        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            title = { Text("Create Wardrobe Reminder") },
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
                    Text("Schedule Reminder")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddReminderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Set App Lock PIN Dialog
    if (showAppLockPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAppLockPinDialog = false },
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
                    Text("Enable Lock")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAppLockPinDialog = false }) {
                    Text("Cancel")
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
        val (title, body) = when (type) {
            "HELP" -> "Help & Support" to "Add garments via Camera or Photo Picker in the Wardrobe tab, build visual outfits in the Outfits tab, explore Rule-Based Combinations, schedule looks on the Calendar, and back up your closet anytime as a portable JSON or PDF report. Contact: gadgetexplorerpro@gmail.com."
            else -> "About Wearly" to "Wearly — Digital Wardrobe & Outfit Planner.\nTagline: Your Wardrobe. Your Style. Your Everyday.\nDesigned with a fashion-editorial aesthetic, local-first wardrobe storage, and secure Google Sign-In."
        }
        AlertDialog(
            onDismissRequest = { legalModalType = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = { legalModalType = null }) {
                    Text("Close")
                }
            }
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
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsInfoLink(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personal Style & Size Profile") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Text("Clear All Private Measurements")
                }
            }
        },
        confirmButton = {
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
                }
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun WearlyProSubscriptionDialog(
    billingState: BillingUiState,
    onDismiss: () -> Unit,
    onPurchasePlan: (WearlyPlanOffer) -> Unit,
    onRestorePurchases: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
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
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("FREE VERSION vs WEARLY PRO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("• Free: Up to ${WearlyBillingManager.FREE_MAX_CLOTHING_ITEMS} clothing items & ${WearlyBillingManager.FREE_MAX_OUTFITS} outfits", style = MaterialTheme.typography.bodySmall)
                        Text("• Wearly Pro: Unlimited wardrobe items, outfits & collections", style = MaterialTheme.typography.bodySmall)
                        Text("• Wearly Pro: Advanced rule suggestions, statistics, travel packing planner, PDF reports & backup", style = MaterialTheme.typography.bodySmall)
                    }
                }

                billingState.availablePlans.forEach { offer ->
                    OutlinedCard(
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(offer.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    offer.formattedPrice,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = offer.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { onPurchasePlan(offer) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Subscribe with Google Play (${offer.billingCycle})")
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
                    Text("Restore Existing Google Play Purchases")
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
