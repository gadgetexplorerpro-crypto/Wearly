package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Radius: buttons 16dp, cards 24dp, sheets 28dp
val WearlyShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WearlyTheme(
    themeMode: String = "SYSTEM",
    accentPalette: String = "CHAMPAGNE",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val normalizedAccent = accentPalette.uppercase()
    val isNoir = normalizedAccent.contains("NOIR")
    val isBeige = normalizedAccent.contains("BEIGE")
    val isLavender = normalizedAccent.contains("LAVENDER")

    val primaryLight = when {
        isNoir -> NoirPrimary
        isBeige -> SoftBeigePrimary
        isLavender -> MutedLavenderPrimary
        else -> ChampagneGoldPrimary
    }
    val onPrimaryLight = when {
        isNoir || isLavender -> PurePaperWhite
        else -> CharcoalInk
    }
    val primaryContainerLight = when {
        isNoir -> NoirContainer
        isBeige -> SoftBeigeContainer
        isLavender -> MutedLavenderContainer
        else -> ChampagneGoldContainer
    }
    val onPrimaryContainerLight = when {
        isNoir -> OnNoirContainer
        isBeige -> OnSoftBeigeContainer
        isLavender -> OnMutedLavenderContainer
        else -> OnChampagneGoldContainer
    }

    val primaryDark = when {
        isNoir -> SilkIvoryText
        isBeige -> DarkBeigePrimary
        isLavender -> DarkLavenderPrimary
        else -> DarkChampagneGold
    }
    val primaryContainerDark = when {
        isNoir -> ElevatedAtelierSurface
        isBeige -> DarkBeigeContainer
        isLavender -> DarkLavenderContainer
        else -> DarkChampagneContainer
    }

    // Override all surfaceContainer* and surfaceTint tokens so Material 3 dialogs,
    // bottom sheets, and cards use Warm Ivory (#FAF8F5) / Dark Charcoal (#1A1A1D)
    // and never show an unwanted lavender sheet background.
    val lightScheme = lightColorScheme(
        primary = primaryLight,
        onPrimary = onPrimaryLight,
        primaryContainer = primaryContainerLight,
        onPrimaryContainer = onPrimaryContainerLight,
        secondary = ChampagneGoldDeep,
        onSecondary = Color.White,
        secondaryContainer = ChampagneGoldContainer,
        onSecondaryContainer = OnChampagneGoldContainer,
        tertiary = EspressoSlate,
        onTertiary = Color.White,
        tertiaryContainer = SoftPorcelain,
        onTertiaryContainer = CharcoalInk,
        background = WarmAlabaster,
        onBackground = CharcoalInk,
        surface = PurePaperWhite,
        onSurface = CharcoalInk,
        surfaceVariant = SoftPorcelain,
        onSurfaceVariant = MutedStone,
        surfaceTint = Color.Transparent,
        surfaceBright = PurePaperWhite,
        surfaceDim = SoftPorcelain,
        surfaceContainerLowest = PurePaperWhite,
        surfaceContainerLow = WarmAlabaster,
        surfaceContainer = WarmAlabaster,
        surfaceContainerHigh = WarmAlabaster,
        surfaceContainerHighest = SoftPorcelain,
        outline = EditorialBorderLight,
        outlineVariant = EditorialBorderLight.copy(alpha = 0.7f),
        error = CrimsonAlert
    )

    val darkScheme = darkColorScheme(
        primary = primaryDark,
        onPrimary = ObsidianNight,
        primaryContainer = primaryContainerDark,
        onPrimaryContainer = SilkIvoryText,
        secondary = DarkChampagneGold,
        onSecondary = ObsidianNight,
        secondaryContainer = DarkChampagneContainer,
        onSecondaryContainer = SilkIvoryText,
        tertiary = MutedPewterText,
        onTertiary = ObsidianNight,
        tertiaryContainer = ElevatedAtelierSurface,
        onTertiaryContainer = SilkIvoryText,
        background = ObsidianNight,
        onBackground = SilkIvoryText,
        surface = CharcoalSurface,
        onSurface = SilkIvoryText,
        surfaceVariant = ElevatedAtelierSurface,
        onSurfaceVariant = MutedPewterText,
        surfaceTint = Color.Transparent,
        surfaceBright = ElevatedAtelierSurface,
        surfaceDim = ObsidianNight,
        surfaceContainerLowest = ObsidianNight,
        surfaceContainerLow = CharcoalSurface,
        surfaceContainer = CharcoalSurface,
        surfaceContainerHigh = ElevatedAtelierSurface,
        surfaceContainerHighest = ElevatedAtelierSurface,
        outline = EditorialBorderDark,
        outlineVariant = EditorialBorderDark.copy(alpha = 0.7f),
        error = Color(0xFFE57373)
    )

    MaterialTheme(
        colorScheme = if (isDark) darkScheme else lightScheme,
        typography = Typography,
        shapes = WearlyShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    WearlyTheme(
        themeMode = if (darkTheme) "DARK" else "LIGHT",
        content = content
    )
}
