package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ConfirmDeletionDialog
import com.example.ui.components.WearlyIcons
import com.example.util.WearlyLegalConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    githubBaseUrl: String,
    onBack: () -> Unit,
    onOpenDeleteAccountPage: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val privacyUrl = WearlyLegalConfig.privacyPolicyUrl(githubBaseUrl)
    val deleteDataUrl = WearlyLegalConfig.deleteDataUrl(githubBaseUrl)
    val deleteAccountUrl = WearlyLegalConfig.deleteAccountUrl(githubBaseUrl)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("privacy_policy_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 760.dp)) {
                    Text(
                        text = "WEARLY • PRIVACY & DATA GOVERNANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Wearly Privacy Policy",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Effective Date: December 6, 2026 • Package: com.wearly.vxrplm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LegalSectionCard(
                    title = "1. Information We Collect",
                    body = "When you sign in with Google, Wearly receives your basic Google account identifiers (User ID, display name, email address, and optional profile photo URL) via Firebase Authentication. Your wardrobe garments, photographs, outfits, calendar schedules, wishlists, travel packing checklists, and optional body measurements are stored privately in on-device encrypted app storage (SQLite / Room). Only your authenticated account metadata and wardrobe summary counts are stored in your user-isolated Cloud Firestore record."
                )
            }

            item {
                LegalSectionCard(
                    title = "2. How Your Information Is Used",
                    body = "Your account credentials authenticate your private Wearly workspace and protect your account preferences. Your garment records and photos are used solely to render your digital wardrobe, calculate rule-based outfit suggestions locally on your device, compute cost-per-wear analytics, and generate user-requested PDF or JSON exports. Wearly never sells your data, serves behavioral ads, or uploads your personal clothing photos to external servers."
                )
            }

            item {
                LegalSectionCard(
                    title = "3. Device Permissions",
                    body = "• Camera: Optional, requested only when you capture a garment photo inside the Wardrobe tab.\n• Photo Picker: Zero-permission Android system picker used to import existing garment photos.\n• Notifications: Optional, requested only when you enable scheduled outfit or packing reminders."
                )
            }

            item {
                LegalSectionCard(
                    title = "4. Data Deletion & Account Deletion Rights",
                    body = "You have complete sovereignty over your data. At any time inside Profile & Settings -> Account & Data Management, you can:\n• Delete Data Only: Permanently erase all wardrobe items, photos, outfits, schedules, and cloud sync records while keeping your login account.\n• Delete Account & All Data: Permanently delete your local database, stored photos, Cloud Firestore account document, and Firebase Authentication user account immediately."
                )
            }

            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "GitHub Hosted Legal & Deletion URLs",
                            style = MaterialTheme.typography.titleMedium
                        )
                        GithubUrlRow(
                            label = "Privacy Policy URL",
                            url = privacyUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, privacyUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Wearly Privacy Policy URL", privacyUrl)
                                onShowMessage("Copied Privacy Policy GitHub URL.")
                            }
                        )
                        GithubUrlRow(
                            label = "Delete Data URL",
                            url = deleteDataUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, deleteDataUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Wearly Delete Data URL", deleteDataUrl)
                                onShowMessage("Copied Delete Data GitHub URL.")
                            }
                        )
                        GithubUrlRow(
                            label = "Delete Account URL",
                            url = deleteAccountUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, deleteAccountUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Wearly Delete Account URL", deleteAccountUrl)
                                onShowMessage("Copied Delete Account GitHub URL.")
                            }
                        )
                        Button(
                            onClick = onOpenDeleteAccountPage,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Manage Account & Data Deletion")
                        }
                    }
                }
            }

            item {
                LegalSectionCard(
                    title = "5. Contact Support",
                    body = "For privacy or data deletion inquiries, contact the Wearly support team at gadgetexplorerpro@gmail.com."
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAndConditionsScreen(
    githubBaseUrl: String,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val termsUrl = WearlyLegalConfig.termsUrl(githubBaseUrl)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Terms & Conditions") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("terms_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("terms_conditions_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 760.dp)) {
                    Text(
                        text = "WEARLY • TERMS OF SERVICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Terms & Conditions",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Effective Date: December 6, 2026 • Wearly (com.wearly.vxrplm)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LegalSectionCard(
                    title = "1. Acceptance of Terms",
                    body = "By creating an account, signing in with Google, or using Wearly – Digital Wardrobe & Outfit Planner, you agree to be bound by these Terms & Conditions and our Privacy Policy."
                )
            }

            item {
                LegalSectionCard(
                    title = "2. Accounts & Access",
                    body = "Wearly uses Google Sign-In via Firebase Authentication to manage user sessions securely. You are responsible for safeguarding access to your Google account and any optional Wearly App Lock passcode enabled on your device."
                )
            }

            item {
                LegalSectionCard(
                    title = "3. User Content & Backups",
                    body = "You retain 100% ownership of all garment photos, outfit titles, notes, and style profiles stored in Wearly. Because core wardrobe records and photos are stored locally on your device, we recommend exporting periodic JSON backups via Profile & Settings."
                )
            }

            item {
                LegalSectionCard(
                    title = "4. Subscriptions & Wearly Pro",
                    body = "Optional Wearly Pro plans (monthly, yearly, or lifetime) unlock expanded wardrobe capacity and reporting tools. Purchases and renewals are processed and managed strictly by Google Play Billing under Google Play's payment terms."
                )
            }

            item {
                LegalSectionCard(
                    title = "5. Account Termination & Data Deletion",
                    body = "You may delete your wardrobe data or permanently delete your entire Wearly account at any time from inside the app or via our GitHub Account Deletion page. Account deletion immediately removes your cloud account record and local data."
                )
            }

            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Official GitHub Terms URL",
                            style = MaterialTheme.typography.titleMedium
                        )
                        GithubUrlRow(
                            label = "Terms & Conditions URL",
                            url = termsUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, termsUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Wearly Terms URL", termsUrl)
                                onShowMessage("Copied Terms & Conditions GitHub URL.")
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataAndAccountDeletionScreen(
    githubBaseUrl: String,
    isSignedIn: Boolean,
    userEmail: String?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onDeleteDataOnly: (() -> Unit)?,
    onDeleteAccountPermanently: (() -> Unit)?,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val deleteAccountUrl = WearlyLegalConfig.deleteAccountUrl(githubBaseUrl)
    val deleteDataUrl = WearlyLegalConfig.deleteDataUrl(githubBaseUrl)

    var showConfirmDeleteData by remember { mutableStateOf(false) }
    var showConfirmDeleteAccount by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Account & Data Deletion") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("deletion_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("account_data_deletion_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 760.dp)) {
                    Text(
                        text = "GOOGLE PLAY DATA SAFETY & ACCOUNT CONTROL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Delete Data & Delete Account",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Manage erasure of your wardrobe data or permanent removal of your Wearly account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isSignedIn) {
                item {
                    OutlinedCard(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Signed in as ${userEmail ?: "Google Account"}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Choose whether to clear only your wardrobe & cloud sync data (keeping your account) or permanently delete your entire account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (isBusy) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Processing deletion request...", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            if (onDeleteDataOnly != null) {
                                OutlinedButton(
                                    onClick = { showConfirmDeleteData = true },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth().testTag("deletion_screen_delete_data_btn")
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Delete All Wardrobe Data (Keep Account)")
                                }
                            }

                            if (onDeleteAccountPermanently != null) {
                                Button(
                                    onClick = { showConfirmDeleteAccount = true },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("deletion_screen_delete_account_btn")
                                ) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Delete Account & All Data Permanently")
                                }
                            }
                        }
                    }
                }
            }

            item {
                LegalSectionCard(
                    title = "What Gets Deleted",
                    body = "• Delete Data Only: Erases all clothing items, garment photographs, thumbnails, outfits, calendar plans, wear history, wishlist items, trips, packing lists, private measurements, and Cloud Firestore data_records.\n• Delete Account & All Data: Erases all of the above PLUS deletes your Firestore user account document and permanently removes your Firebase Authentication login account."
                )
            }

            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "GitHub Deletion URLs (For Google Play Console)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        GithubUrlRow(
                            label = "Delete Account URL",
                            url = deleteAccountUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, deleteAccountUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Delete Account URL", deleteAccountUrl)
                                onShowMessage("Copied Delete Account GitHub URL.")
                            }
                        )
                        GithubUrlRow(
                            label = "Delete Data URL",
                            url = deleteDataUrl,
                            onOpen = {
                                if (!WearlyLegalConfig.openUrlInBrowser(context, deleteDataUrl)) {
                                    onShowMessage("No browser available to open URL.")
                                }
                            },
                            onCopy = {
                                WearlyLegalConfig.copyUrlToClipboard(context, "Delete Data URL", deleteDataUrl)
                                onShowMessage("Copied Delete Data GitHub URL.")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDeleteData && onDeleteDataOnly != null) {
        ConfirmDeletionDialog(
            title = "Delete All Wardrobe Data?",
            message = "This permanently erases all local garments, photos, outfits, calendar plans, wishlist items, and cloud sync records. Your Wearly login account remains active.",
            confirmButtonText = "Delete Data",
            onConfirm = onDeleteDataOnly,
            onDismiss = { showConfirmDeleteData = false }
        )
    }

    if (showConfirmDeleteAccount && onDeleteAccountPermanently != null) {
        ConfirmDeletionDialog(
            title = "Permanently Delete Account?",
            message = "This will immediately erase all wardrobe data, photos, cloud records, and permanently delete your Wearly Google login account. This action cannot be undone.",
            confirmButtonText = "Delete Account",
            onConfirm = onDeleteAccountPermanently,
            onDismiss = { showConfirmDeleteAccount = false }
        )
    }
}

@Composable
fun GithubLegalUrlsSectionCard(
    githubBaseUrl: String,
    onUpdateGithubBaseUrl: (String) -> Unit,
    onOpenPrivacyScreen: () -> Unit,
    onOpenTermsScreen: () -> Unit,
    onOpenDeletionScreen: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditGithubDialog by remember { mutableStateOf(false) }

    val privacyUrl = WearlyLegalConfig.privacyPolicyUrl(githubBaseUrl)
    val termsUrl = WearlyLegalConfig.termsUrl(githubBaseUrl)
    val deleteAccountUrl = WearlyLegalConfig.deleteAccountUrl(githubBaseUrl)
    val deleteDataUrl = WearlyLegalConfig.deleteDataUrl(githubBaseUrl)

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
                        text = "LEGAL PAGES & GITHUB PLAY CONSOLE URLS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Privacy, Terms & Deletion URLs",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                TextButton(onClick = { showEditGithubDialog = true }) {
                    Text("Edit GitHub URL")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPrivacyScreen,
                    modifier = Modifier.weight(1f).testTag("settings_open_privacy_btn")
                ) {
                    Text("Privacy Page")
                }
                OutlinedButton(
                    onClick = onOpenTermsScreen,
                    modifier = Modifier.weight(1f).testTag("settings_open_terms_btn")
                ) {
                    Text("Terms Page")
                }
            }

            OutlinedButton(
                onClick = onOpenDeletionScreen,
                modifier = Modifier.fillMaxWidth().testTag("settings_open_deletion_btn")
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Account & Data Deletion Center")
            }

            HorizontalDivider()

            GithubUrlRow(
                label = "Privacy Policy URL",
                url = privacyUrl,
                onOpen = {
                    if (!WearlyLegalConfig.openUrlInBrowser(context, privacyUrl)) {
                        onShowMessage("No browser available to open URL.")
                    }
                },
                onCopy = {
                    WearlyLegalConfig.copyUrlToClipboard(context, "Privacy Policy URL", privacyUrl)
                    onShowMessage("Copied Privacy Policy GitHub URL.")
                }
            )
            GithubUrlRow(
                label = "Terms & Conditions URL",
                url = termsUrl,
                onOpen = {
                    if (!WearlyLegalConfig.openUrlInBrowser(context, termsUrl)) {
                        onShowMessage("No browser available to open URL.")
                    }
                },
                onCopy = {
                    WearlyLegalConfig.copyUrlToClipboard(context, "Terms URL", termsUrl)
                    onShowMessage("Copied Terms & Conditions GitHub URL.")
                }
            )
            GithubUrlRow(
                label = "Delete Account URL",
                url = deleteAccountUrl,
                onOpen = {
                    if (!WearlyLegalConfig.openUrlInBrowser(context, deleteAccountUrl)) {
                        onShowMessage("No browser available to open URL.")
                    }
                },
                onCopy = {
                    WearlyLegalConfig.copyUrlToClipboard(context, "Delete Account URL", deleteAccountUrl)
                    onShowMessage("Copied Delete Account GitHub URL.")
                }
            )
            GithubUrlRow(
                label = "Delete Data URL",
                url = deleteDataUrl,
                onOpen = {
                    if (!WearlyLegalConfig.openUrlInBrowser(context, deleteDataUrl)) {
                        onShowMessage("No browser available to open URL.")
                    }
                },
                onCopy = {
                    WearlyLegalConfig.copyUrlToClipboard(context, "Delete Data URL", deleteDataUrl)
                    onShowMessage("Copied Delete Data GitHub URL.")
                }
            )
        }
    }

    if (showEditGithubDialog) {
        var username by remember { mutableStateOf("") }
        var repoName by remember { mutableStateOf("wearly") }
        var directUrl by remember { mutableStateOf(githubBaseUrl) }

        AlertDialog(
            onDismissRequest = { showEditGithubDialog = false },
            title = { Text("Configure GitHub Pages URL") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your GitHub username & repository name (with GitHub Pages enabled from /docs) or paste your full base URL:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                val built = WearlyLegalConfig.buildGithubPagesBaseUrl(it, repoName)
                                if (built.isNotBlank()) directUrl = built
                            },
                            label = { Text("GitHub User") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = repoName,
                            onValueChange = {
                                repoName = it
                                val built = WearlyLegalConfig.buildGithubPagesBaseUrl(username, it)
                                if (built.isNotBlank()) directUrl = built
                            },
                            label = { Text("Repo") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = directUrl,
                        onValueChange = { directUrl = it },
                        label = { Text("GitHub Pages Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateGithubBaseUrl(directUrl)
                        showEditGithubDialog = false
                        onShowMessage("Updated GitHub legal & deletion URLs.")
                    }
                ) {
                    Text("Save URLs")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditGithubDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LegalSectionCard(
    title: String,
    body: String
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GithubUrlRow(
    label: String,
    url: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row {
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = WearlyIcons.ContentCopy,
                        contentDescription = "Copy $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
                TextButton(onClick = onOpen) {
                    Text("Open")
                }
            }
        }
    }
}
