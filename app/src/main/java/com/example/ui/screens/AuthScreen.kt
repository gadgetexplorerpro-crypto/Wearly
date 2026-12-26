package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.auth.attemptAutoSignIn
import com.example.ui.components.LuxuryChip
import com.example.ui.components.WearlyElevatedCard
import com.example.ui.components.WearlyIcons
import com.example.ui.components.WearlySpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class StyleQuizProfile(
    val genderExpression: String = "Classic & Fluid",
    val signatureStyles: List<String> = listOf("Minimal Luxury", "Quiet Tailoring"),
    val palettePreference: List<String> = listOf("Warm Ivory", "Champagne Gold", "Charcoal"),
    val monthlyBudgetTier: String = "$300 – $800 / mo",
    val primaryOccasions: List<String> = listOf("Atelier Work", "Evening Soirée", "Weekend Travel"),
    val completedQuiz: Boolean = false
)

object WearlyOnboardingManager {
    private const val PREFS = "wearly_luxury_onboarding_prefs"
    private const val KEY_SEEN_INTRO = "seen_intro_slides"
    private const val KEY_COMPLETED_QUIZ = "completed_style_quiz"
    private const val KEY_GENDER = "quiz_gender"
    private const val KEY_STYLES = "quiz_styles"
    private const val KEY_COLORS = "quiz_colors"
    private const val KEY_BUDGET = "quiz_budget"
    private const val KEY_OCCASIONS = "quiz_occasions"

    fun hasCompletedIntro(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SEEN_INTRO, false)

    fun markIntroCompleted(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SEEN_INTRO, true)
            .apply()
    }

    fun loadQuizProfile(context: Context): StyleQuizProfile {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val completed = prefs.getBoolean(KEY_COMPLETED_QUIZ, false)
        val gender = prefs.getString(KEY_GENDER, "Classic & Fluid") ?: "Classic & Fluid"
        val styles = prefs.getString(KEY_STYLES, "Minimal Luxury,Quiet Tailoring")
            ?.split(",")?.filter { it.isNotBlank() }.orEmpty()
        val colors = prefs.getString(KEY_COLORS, "Warm Ivory,Champagne Gold,Charcoal")
            ?.split(",")?.filter { it.isNotBlank() }.orEmpty()
        val budget = prefs.getString(KEY_BUDGET, "$300 – $800 / mo") ?: "$300 – $800 / mo"
        val occasions = prefs.getString(KEY_OCCASIONS, "Atelier Work,Evening Soirée,Weekend Travel")
            ?.split(",")?.filter { it.isNotBlank() }.orEmpty()
        return StyleQuizProfile(
            genderExpression = gender,
            signatureStyles = styles.ifEmpty { listOf("Minimal Luxury") },
            palettePreference = colors.ifEmpty { listOf("Warm Ivory", "Champagne Gold") },
            monthlyBudgetTier = budget,
            primaryOccasions = occasions.ifEmpty { listOf("Everyday Chic") },
            completedQuiz = completed
        )
    }

    fun saveQuizProfile(context: Context, profile: StyleQuizProfile) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_COMPLETED_QUIZ, true)
            .putString(KEY_GENDER, profile.genderExpression)
            .putString(KEY_STYLES, profile.signatureStyles.joinToString(","))
            .putString(KEY_COLORS, profile.palettePreference.joinToString(","))
            .putString(KEY_BUDGET, profile.monthlyBudgetTier)
            .putString(KEY_OCCASIONS, profile.primaryOccasions.joinToString(","))
            .apply()
    }
}

private enum class AuthLegalPage {
    NONE,
    PRIVACY,
    TERMS
}

private enum class OnboardingStage {
    SPLASH,
    INTRO_SLIDES,
    STYLE_QUIZ,
    LOGIN
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WearlyAuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val alreadySeenIntro = remember { WearlyOnboardingManager.hasCompletedIntro(context) }
    var stage by rememberSaveable {
        mutableStateOf(if (alreadySeenIntro) OnboardingStage.LOGIN else OnboardingStage.SPLASH)
    }
    var slideIndex by rememberSaveable { mutableIntStateOf(0) }
    var quizStep by rememberSaveable { mutableIntStateOf(0) }

    var selectedGender by rememberSaveable { mutableStateOf("Classic & Fluid") }
    var selectedStyles by rememberSaveable { mutableStateOf(listOf("Minimal Luxury", "Quiet Tailoring")) }
    var selectedColors by rememberSaveable { mutableStateOf(listOf("Warm Ivory", "Champagne Gold", "Charcoal")) }
    var selectedBudget by rememberSaveable { mutableStateOf("$300 – $800 / mo") }
    var selectedOccasions by rememberSaveable { mutableStateOf(listOf("Atelier Work", "Evening Soirée")) }

    var activeLegalPage by rememberSaveable { mutableStateOf(AuthLegalPage.NONE) }
    var acceptedTermsAndPrivacy by rememberSaveable { mutableStateOf(true) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    var autoSignInChecked by rememberSaveable { mutableStateOf(false) }

    // Animated Splash Screen Transition
    LaunchedEffect(stage) {
        if (stage == OnboardingStage.SPLASH) {
            delay(1300L)
            stage = if (alreadySeenIntro) OnboardingStage.LOGIN else OnboardingStage.INTRO_SLIDES
        }
    }

    LaunchedEffect(Unit) {
        if (!autoSignInChecked) {
            autoSignInChecked = true
            delay(450L)
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    when (activeLegalPage) {
        AuthLegalPage.PRIVACY -> {
            PrivacyPolicyScreen(
                onBack = { activeLegalPage = AuthLegalPage.NONE },
                onOpenDeleteAccountPage = { activeLegalPage = AuthLegalPage.NONE },
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
            )
            return
        }
        AuthLegalPage.TERMS -> {
            TermsAndConditionsScreen(
                onBack = { activeLegalPage = AuthLegalPage.NONE },
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
            )
            return
        }
        AuthLegalPage.NONE -> Unit
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = stage,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "onboarding_stage_transition"
            ) { currentStage ->
                when (currentStage) {
                    OnboardingStage.SPLASH -> LuxurySplashView()
                    OnboardingStage.INTRO_SLIDES -> LuxuryIntroSlidesView(
                        slideIndex = slideIndex,
                        onSlideChange = { slideIndex = it },
                        onStartStyleQuiz = { stage = OnboardingStage.STYLE_QUIZ },
                        onSkipToSignIn = {
                            WearlyOnboardingManager.markIntroCompleted(context)
                            stage = OnboardingStage.LOGIN
                        }
                    )
                    OnboardingStage.STYLE_QUIZ -> LuxuryStyleQuizView(
                        quizStep = quizStep,
                        selectedGender = selectedGender,
                        onSelectGender = { selectedGender = it },
                        selectedStyles = selectedStyles,
                        onToggleStyle = { style ->
                            selectedStyles = if (style in selectedStyles && selectedStyles.size > 1) {
                                selectedStyles - style
                            } else if (style !in selectedStyles) {
                                selectedStyles + style
                            } else selectedStyles
                        },
                        selectedColors = selectedColors,
                        onToggleColor = { c ->
                            selectedColors = if (c in selectedColors && selectedColors.size > 1) {
                                selectedColors - c
                            } else if (c !in selectedColors) {
                                selectedColors + c
                            } else selectedColors
                        },
                        selectedBudget = selectedBudget,
                        onSelectBudget = { selectedBudget = it },
                        selectedOccasions = selectedOccasions,
                        onToggleOccasion = { occ ->
                            selectedOccasions = if (occ in selectedOccasions && selectedOccasions.size > 1) {
                                selectedOccasions - occ
                            } else if (occ !in selectedOccasions) {
                                selectedOccasions + occ
                            } else selectedOccasions
                        },
                        onNextStep = {
                            if (quizStep < 4) {
                                quizStep++
                            } else {
                                WearlyOnboardingManager.saveQuizProfile(
                                    context,
                                    StyleQuizProfile(
                                        genderExpression = selectedGender,
                                        signatureStyles = selectedStyles,
                                        palettePreference = selectedColors,
                                        monthlyBudgetTier = selectedBudget,
                                        primaryOccasions = selectedOccasions,
                                        completedQuiz = true
                                    )
                                )
                                WearlyOnboardingManager.markIntroCompleted(context)
                                stage = OnboardingStage.LOGIN
                            }
                        },
                        onPrevStep = {
                            if (quizStep > 0) quizStep-- else stage = OnboardingStage.INTRO_SLIDES
                        }
                    )
                    OnboardingStage.LOGIN -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 24.dp)
                                .testTag("wearly_login_screen"),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            // Editorial Hero Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(MaterialTheme.shapes.extraLarge)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_editorial_wardrobe_hero_1796455281219),
                                    contentDescription = "Wearly Editorial Wardrobe",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.15f),
                                                    Color.Black.copy(alpha = 0.78f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(22.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_wearly_app_logo),
                                            contentDescription = "Wearly App Logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(MaterialTheme.shapes.medium)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = "WEARLY • PRIVATE ATELIER",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Your Wardrobe.\nYour Style. Your Everyday.",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Style DNA Pill Preview + Option to Customize Style Quiz
                            val savedQuiz = remember(stage) { WearlyOnboardingManager.loadQuizProfile(context) }
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(WearlySpacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(WearlySpacing.md)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sign in to Your Atelier",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                quizStep = 0
                                                stage = OnboardingStage.STYLE_QUIZ
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Style Quiz", maxLines = 1, softWrap = false)
                                        }
                                    }
                                    Text(
                                        text = "Curate garments with private on-device storage, consult your AI Personal Stylist, and plan seasonal looks with effortless elegance.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = WearlyIcons.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Style DNA: ${savedQuiz.signatureStyles.take(2).joinToString(" • ")} (${savedQuiz.monthlyBudgetTier})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            // Agreement Checkbox & Legal Page Links on Login Page
                            WearlyElevatedCard(
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(WearlySpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Checkbox(
                                            checked = acceptedTermsAndPrivacy,
                                            onCheckedChange = {
                                                acceptedTermsAndPrivacy = it
                                                if (it) authErrorMessage = null
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("login_legal_checkbox")
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "I agree to Wearly's Privacy Policy and Terms & Conditions.",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        TextButton(
                                            onClick = { activeLegalPage = AuthLegalPage.PRIVACY },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("login_privacy_policy_link")
                                        ) {
                                            Text("Privacy Policy", maxLines = 1, softWrap = false)
                                        }
                                        TextButton(
                                            onClick = { activeLegalPage = AuthLegalPage.TERMS },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("login_terms_link")
                                        ) {
                                            Text("Terms & Conditions", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }

                            if (authErrorMessage != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authErrorMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            // Primary Google Sign-In Action (Required for Cloud Firestore zero-trust rules)
                            GoogleSignInButton(
                                enabled = acceptedTermsAndPrivacy,
                                label = "Sign in with Google",
                                onAuthSuccess = {
                                    authErrorMessage = null
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    authErrorMessage = msg
                                }
                            )

                            if (!acceptedTermsAndPrivacy) {
                                Text(
                                    text = "Please accept the Privacy Policy and Terms & Conditions to continue.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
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
private fun LuxurySplashView() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 12.dp,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .size(112.dp)
                .scale(pulseScale)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_wearly_app_logo),
                contentDescription = "Wearly Luxury Emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "W E A R L Y",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "THE PRIVATE DIGITAL WARDROBE & ATELIER",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LuxuryIntroSlidesView(
    slideIndex: Int,
    onSlideChange: (Int) -> Unit,
    onStartStyleQuiz: () -> Unit,
    onSkipToSignIn: () -> Unit
) {
    val slides = listOf(
        Triple(
            "CURATED ARCHIVE",
            "Every Piece, Elevated",
            "Digitize your wardrobe with studio background isolation, cost-per-wear valuation, and archival precision."
        ),
        Triple(
            "BESPOKE STYLING",
            "Your AI Personal Stylist",
            "Compose editorial silhouettes on the interactive canvas or ask your Gemini AI Stylist for occasion-tailored looks."
        ),
        Triple(
            "INTENTIONAL LIVING",
            "Plan, Pack & Sustain",
            "Schedule daily looks on your calendar, generate travel capsule checklists, and track your sustainability score."
        )
    )
    val current = slides[slideIndex.coerceIn(0, slides.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WEARLY ATELIER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(
                onClick = onSkipToSignIn,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Skip", maxLines = 1, softWrap = false)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_editorial_wardrobe_hero_1796455281219),
                        contentDescription = current.second,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "0${slideIndex + 1} • ${current.first}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = current.second,
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = current.third,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Progress dots with accessible touch targets
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                slides.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(8.dp)
                            .width(if (idx == slideIndex) 28.dp else 10.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == slideIndex) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                            .clickable { onSlideChange(idx) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (slideIndex < slides.lastIndex) {
                        onSlideChange(slideIndex + 1)
                    } else {
                        onSkipToSignIn()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (slideIndex < slides.lastIndex) "Continue" else "Get Started & Sign In",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onStartStyleQuiz,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Personalize Style DNA (Optional)", maxLines = 1, softWrap = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LuxuryStyleQuizView(
    quizStep: Int,
    selectedGender: String,
    onSelectGender: (String) -> Unit,
    selectedStyles: List<String>,
    onToggleStyle: (String) -> Unit,
    selectedColors: List<String>,
    onToggleColor: (String) -> Unit,
    selectedBudget: String,
    onSelectBudget: (String) -> Unit,
    selectedOccasions: List<String>,
    onToggleOccasion: (String) -> Unit,
    onNextStep: () -> Unit,
    onPrevStep: () -> Unit
) {
    val stepTitles = listOf(
        "Silhouette & Expression",
        "Signature Aesthetic",
        "Core Color Story",
        "Wardrobe Investment",
        "Primary Occasions"
    )
    val stepSubtitles = listOf(
        "Select the primary wardrobe focus for your daily curation.",
        "Choose two or more editorial moods that define your personal taste.",
        "Pick the tones that anchor your capsule wardrobe.",
        "Set a monthly acquisition target for gap analysis and cost-per-wear.",
        "Which settings do you dress for most frequently?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STYLE DNA QUIZ • STEP ${quizStep + 1} OF 5",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = onPrevStep,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Back", maxLines = 1, softWrap = false)
                }
            }
            LinearProgressIndicator(
                progress = { (quizStep + 1) / 5f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stepTitles[quizStep],
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                text = stepSubtitles[quizStep],
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (quizStep) {
                0 -> {
                    listOf(
                        "Womenswear Atelier",
                        "Menswear Tailoring",
                        "Classic & Fluid",
                        "Avant-Garde Unisex"
                    ).forEach { option ->
                        QuizSelectionCard(
                            title = option,
                            selected = selectedGender == option,
                            onClick = { onSelectGender(option) }
                        )
                    }
                }
                1 -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "Minimal Luxury",
                            "Quiet Tailoring",
                            "Parisian Chic",
                            "Architectural Noir",
                            "Contemporary Street",
                            "Resort Linen",
                            "Vintage Archive",
                            "Monochrome Editorial"
                        ).forEach { style ->
                            val isSelected = style in selectedStyles
                            LuxuryChip(
                                label = style,
                                selected = isSelected,
                                leadingIcon = if (isSelected) Icons.Default.Check else null,
                                onClick = { onToggleStyle(style) }
                            )
                        }
                    }
                }
                2 -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "Warm Ivory",
                            "Champagne Gold",
                            "Charcoal",
                            "Espresso",
                            "Camel & Sand",
                            "Sage Olive",
                            "Midnight Navy",
                            "Burgundy Wine"
                        ).forEach { tone ->
                            val isSelected = tone in selectedColors
                            LuxuryChip(
                                label = tone,
                                selected = isSelected,
                                leadingIcon = if (isSelected) Icons.Default.Check else null,
                                onClick = { onToggleColor(tone) }
                            )
                        }
                    }
                }
                3 -> {
                    listOf(
                        "Under $300 / mo • Mindful Capsule",
                        "$300 – $800 / mo • Contemporary Designer",
                        "$800 – $2,500 / mo • Luxury Investment",
                        "$2,500+ / mo • Haute Couture Collector"
                    ).forEach { tier ->
                        QuizSelectionCard(
                            title = tier,
                            selected = selectedBudget == tier,
                            onClick = { onSelectBudget(tier) }
                        )
                    }
                }
                else -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "Atelier Work",
                            "Evening Soirée",
                            "Weekend Travel",
                            "Gallery & Dining",
                            "Resort & Leisure",
                            "Fitness & Movement",
                            "Black Tie"
                        ).forEach { occ ->
                            val isSelected = occ in selectedOccasions
                            LuxuryChip(
                                label = occ,
                                selected = isSelected,
                                leadingIcon = if (isSelected) Icons.Default.Check else null,
                                onClick = { onToggleOccasion(occ) }
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onNextStep,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = if (quizStep < 4) "Next Step" else "Save Style DNA & Continue",
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuizSelectionCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    WearlyElevatedCard(
        shape = RoundedCornerShape(20.dp),
        containerColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.5.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
