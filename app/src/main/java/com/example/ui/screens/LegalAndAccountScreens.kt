package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.util.WearlyLegalConfig

private data class LegalSection(
    val title: String,
    val body: String
)

/**
 * Full-screen Privacy Policy page inside the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    onOpenDeleteAccountPage: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val policySections = remember {
        listOf(
            LegalSection(
                title = "1. Information We Collect",
                body = "Wearly collects only the information needed to operate your digital wardrobe:\n" +
                    "• Account Identity: When you sign in with Google, we receive your Google UID, display name, email address, and profile photo.\n" +
                    "• Wardrobe Content: Clothing photos, categories, colors, seasons, outfit combinations, calendar plans, wishlist entries, and packing lists are stored locally in your device's Room SQLite database.\n" +
                    "• Cloud Account Summary: Your account profile and wardrobe item/outfit count summary are stored under your private user document in Firebase Firestore."
            ),
            LegalSection(
                title = "2. How We Use Information",
                body = "We use your data exclusively to:\n" +
                    "• Authenticate your account securely via Google Sign-In.\n" +
                    "• Organize your clothing, outfits, calendar plans, and wardrobe analytics.\n" +
                    "• Provide AI Personal Stylist recommendations when you interact with the AI Stylist.\n" +
                    "• Process optional Wearly Pro subscriptions via Google Play Billing.\n" +
                    "We never sell, rent, or share your personal data with third-party advertisers."
            ),
            LegalSection(
                title = "3. Camera, Photos & Permissions",
                body = "• Camera Permission: Used only when you actively capture a photo of a clothing item inside the app.\n" +
                    "• Android Photo Picker: Used to import existing clothing photos from your gallery without requesting broad storage access.\n" +
                    "• Notifications: Used only when you enable outfit reminders in Settings."
            ),
            LegalSection(
                title = "4. Data Security & Zero-Trust Storage",
                body = "All cloud traffic uses HTTPS/TLS encryption. Firebase Firestore security rules enforce strict owner-only access (request.auth.uid == userId) so no other user can read or modify your account records."
            ),
            LegalSection(
                title = "5. Data Retention & Instant Deletion Rights",
                body = "You have full control over your data at all times:\n" +
                    "• Delete Data Only: Erase all local wardrobe items, outfits, photos, and cloud sync records while keeping your Google login active.\n" +
                    "• Delete Account Permanently: Permanently delete your Firebase Authentication account, all Firestore documents, and all local wardrobe data."
            ),
            LegalSection(
                title = "6. Contact & Support",
                body = "For privacy questions or data requests, contact our support team at ${WearlyLegalConfig.SUPPORT_EMAIL}."
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy Policy",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("privacy_policy_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Wearly Privacy Policy",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Version ${WearlyLegalConfig.PRIVACY_VERSION} • Effective December 2026",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Wearly is designed with a privacy-first architecture. Your clothing photos and daily outfits live on your device, and your account data can be erased at any time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(policySections) { section ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Data & Account Controls",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Manage or permanently erase your wardrobe data and account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onOpenDeleteAccountPage,
                            modifier = Modifier.testTag("privacy_open_deletion_btn")
                        ) {
                            Text("Manage", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen Terms & Conditions page inside the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAndConditionsScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val termsSections = remember {
        listOf(
            LegalSection(
                title = "1. Acceptance of Terms",
                body = "By signing in to or using Wearly, you agree to these Terms & Conditions and our Privacy Policy. If you do not agree, please discontinue use of the application."
            ),
            LegalSection(
                title = "2. Use of the Service",
                body = "Wearly provides personal wardrobe organization, outfit creation, calendar planning, travel packing checklists, and AI styling suggestions for personal, non-commercial use. You retain full ownership of all photos and content you add to your wardrobe."
            ),
            LegalSection(
                title = "3. Account Authentication",
                body = "Access to cloud sync and AI Stylist features requires signing in with a valid Google account. You are responsible for maintaining the security of your device and Google account credentials."
            ),
            LegalSection(
                title = "4. Subscriptions & Billing",
                body = "Optional Wearly Pro subscriptions are billed through Google Play and renew automatically unless canceled in Google Play Subscriptions at least 24 hours before the end of the current billing period."
            ),
            LegalSection(
                title = "5. Account Termination & Data Deletion",
                body = "You may delete your wardrobe data or permanently delete your Wearly account at any time from Profile → Data & Account Deletion."
            ),
            LegalSection(
                title = "6. Disclaimer of Warranties & Support",
                body = "Wearly is provided \"as is\" without warranties of any kind. Styling suggestions are for informational purposes only. For support inquiries, contact ${WearlyLegalConfig.SUPPORT_EMAIL}."
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Terms & Conditions",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("terms_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("terms_conditions_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Wearly Terms & Conditions",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Version ${WearlyLegalConfig.TERMS_VERSION} • Effective December 2026",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Please review the terms governing your use of Wearly's digital wardrobe, AI Stylist, and optional subscription features.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(termsSections) { section ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Data & Account Deletion Screen:
 * 1) Delete Data Only (keeps Google account signed in, wipes local Room DB + photos + Firestore data_records)
 * 2) Delete Account Permanently (wipes local data + Firestore user doc + Firebase Auth user)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataAndAccountDeletionScreen(
    isSignedIn: Boolean,
    userEmail: String?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onDeleteDataOnly: () -> Unit,
    onDeleteAccountPermanently: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showDeleteDataConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteAccountConfirmDialog by remember { mutableStateOf(false) }
    var deleteAccountConfirmationText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Data & Account Deletion",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("deletion_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("deletion_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "User Data & Account Control",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isSignedIn) {
                                "Signed in as ${userEmail ?: "Authenticated Google User"}. Choose whether to clear your wardrobe data only or permanently delete your account."
                            } else {
                                "Sign in with Google to delete cloud records, or clear local device data below."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Option 1: Delete Data Only (Keep Account)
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
                            text = "Option 1: Delete Wardrobe Data Only",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Deletes all clothing items, photos, outfits, calendar schedules, wear history, wishlist items, and cloud sync records while keeping your login active.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { showDeleteDataConfirmDialog = true },
                            enabled = !isBusy,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("delete_data_only_button")
                        ) {
                            Text("Delete My Wardrobe Data", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            // Option 2: Delete Account & All Data Permanently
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
                            text = "Option 2: Delete Account Permanently",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Permanently deletes your Wearly Firebase Authentication account, your Firestore profile document, and all local wardrobe data and photos on this device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                deleteAccountConfirmationText = ""
                                showDeleteAccountConfirmDialog = true
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("delete_account_permanently_button")
                        ) {
                            Text("Delete Account Permanently", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDataConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDataConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = { Text("Delete All Wardrobe Data?") },
            text = {
                Text(
                    "This will permanently erase all clothing items, photos, outfits, schedules, and cloud sync records. Your Google sign-in account will remain active."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDataConfirmDialog = false
                        onDeleteDataOnly()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_data_only_btn")
                ) {
                    Text("Delete Data", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDataConfirmDialog = false }) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showDeleteAccountConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = { Text("Permanently Delete Account?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "This action cannot be undone. Your Wearly account, cloud records, and all local wardrobe photos and outfits will be permanently erased."
                    )
                    OutlinedTextField(
                        value = deleteAccountConfirmationText,
                        onValueChange = { deleteAccountConfirmationText = it },
                        label = { Text("Type DELETE to confirm") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_confirm_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountConfirmDialog = false
                        onDeleteAccountPermanently()
                    },
                    enabled = deleteAccountConfirmationText.trim().equals("DELETE", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_account_btn")
                ) {
                    Text("Delete Account", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirmDialog = false }) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}
