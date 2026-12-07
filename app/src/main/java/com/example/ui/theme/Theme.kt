package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val WearlyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WearlyTheme(
    themeMode: String = "SYSTEM",
    accentPalette: String = "LAVENDER",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val primaryLight = when (accentPalette) {
        "BEIGE" -> SoftBeigePrimary
        "NOIR" -> NoirPrimary
        else -> MutedLavenderPrimary
    }
    val primaryContainerLight = when (accentPalette) {
        "BEIGE" -> SoftBeigeContainer
        "NOIR" -> NoirContainer
        else -> MutedLavenderContainer
    }
    val onPrimaryContainerLight = when (accentPalette) {
        "BEIGE" -> OnSoftBeigeContainer
        "NOIR" -> OnNoirContainer
        else -> OnMutedLavenderContainer
    }

    val primaryDark = when (accentPalette) {
        "BEIGE" -> DarkBeigePrimary
        "NOIR" -> SilkIvoryText
        else -> DarkLavenderPrimary
    }
    val primaryContainerDark = when (accentPalette) {
        "BEIGE" -> DarkBeigeContainer
        "NOIR" -> ElevatedAtelierSurface
        else -> DarkLavenderContainer
    }

    val lightScheme = lightColorScheme(
        primary = primaryLight,
        onPrimary = Color.White,
        primaryContainer = primaryContainerLight,
        onPrimaryContainer = onPrimaryContainerLight,
        secondary = SoftBeigePrimary,
        onSecondary = Color.White,
        secondaryContainer = SoftBeigeContainer,
        onSecondaryContainer = OnSoftBeigeContainer,
        tertiary = EspressoSlate,
        background = WarmAlabaster,
        onBackground = CharcoalInk,
        surface = PurePaperWhite,
        onSurface = CharcoalInk,
        surfaceVariant = SoftPorcelain,
        onSurfaceVariant = EspressoSlate,
        outline = EditorialBorderLight,
        outlineVariant = EditorialBorderLight,
        error = CrimsonAlert
    )

    val darkScheme = darkColorScheme(
        primary = primaryDark,
        onPrimary = ObsidianNight,
        primaryContainer = primaryContainerDark,
        onPrimaryContainer = SilkIvoryText,
        secondary = DarkBeigePrimary,
        onSecondary = ObsidianNight,
        secondaryContainer = DarkBeigeContainer,
        onSecondaryContainer = SilkIvoryText,
        tertiary = MutedPewterText,
        background = ObsidianNight,
        onBackground = SilkIvoryText,
        surface = CharcoalSurface,
        onSurface = SilkIvoryText,
        surfaceVariant = ElevatedAtelierSurface,
        onSurfaceVariant = MutedPewterText,
        outline = EditorialBorderDark,
        outlineVariant = EditorialBorderDark,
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
