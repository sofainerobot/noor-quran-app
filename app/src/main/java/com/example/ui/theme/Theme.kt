package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AccentStyle

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    SEPIA,
    DARK
}

val LocalAccentStyle = staticCompositionLocalOf { AccentStyle.EMERALD }

private fun buildLightColors(accentStyle: AccentStyle, sepia: Boolean): ColorScheme {
    val bg = if (sepia) SepiaBackground else IvoryBackground
    val surf = if (sepia) SepiaSurface else CreamSurface
    val surfVar = if (sepia) SepiaSurfaceVariant else WarmSandSurfaceVariant
    val onBg = if (sepia) SepiaOnSurface else CharcoalInk
    val muted = if (sepia) SepiaMutedInk else MutedOliveInk
    val outline = if (sepia) SepiaOutline else WarmOutline

    return when (accentStyle) {
        AccentStyle.EMERALD -> lightColorScheme(
            primary = EmeraldPrimary,
            onPrimary = OnEmeraldPrimary,
            primaryContainer = EmeraldContainer,
            onPrimaryContainer = OnEmeraldContainer,
            secondary = BrassGoldSecondary,
            onSecondary = OnBrassGoldSecondary,
            secondaryContainer = BrassGoldContainer,
            onSecondaryContainer = OnBrassGoldContainer,
            tertiary = OchreTertiary,
            onTertiary = OnOchreTertiary,
            tertiaryContainer = OchreContainer,
            onTertiaryContainer = OnOchreTertiaryContainer,
            background = bg,
            onBackground = onBg,
            surface = surf,
            onSurface = onBg,
            surfaceVariant = surfVar,
            onSurfaceVariant = muted,
            outline = outline
        )

        AccentStyle.GOLD -> lightColorScheme(
            primary = Color(0xFF7F5E16),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFF6E7C4),
            onPrimaryContainer = Color(0xFF3A2906),
            secondary = Color(0xFF0E5A47),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD1ECE3),
            onSecondaryContainer = Color(0xFF062C22),
            tertiary = OchreTertiary,
            onTertiary = OnOchreTertiary,
            tertiaryContainer = OchreContainer,
            onTertiaryContainer = OnOchreTertiaryContainer,
            background = bg,
            onBackground = onBg,
            surface = surf,
            onSurface = onBg,
            surfaceVariant = surfVar,
            onSurfaceVariant = muted,
            outline = outline
        )

        AccentStyle.TEAL -> lightColorScheme(
            primary = Color(0xFF07503A),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFCDEEF1),
            onPrimaryContainer = Color(0xFF042D32),
            secondary = BrassGoldSecondary,
            onSecondary = OnBrassGoldSecondary,
            secondaryContainer = BrassGoldContainer,
            onSecondaryContainer = OnBrassGoldContainer,
            tertiary = OchreTertiary,
            onTertiary = OnOchreTertiary,
            tertiaryContainer = OchreContainer,
            onTertiaryContainer = OnOchreTertiaryContainer,
            background = bg,
            onBackground = onBg,
            surface = surf,
            onSurface = onBg,
            surfaceVariant = surfVar,
            onSurfaceVariant = muted,
            outline = outline
        )
    }
}

private fun buildDarkColors(accentStyle: AccentStyle): ColorScheme = when (accentStyle) {
    AccentStyle.EMERALD -> darkColorScheme(
        primary = JadePrimaryDark,
        onPrimary = OnJadePrimaryDark,
        primaryContainer = ForestContainerDark,
        onPrimaryContainer = OnForestContainerDark,
        secondary = ChampagneGoldDark,
        onSecondary = OnChampagneGoldDark,
        secondaryContainer = GoldContainerDark,
        onSecondaryContainer = OnGoldContainerDark,
        tertiary = OchreContainer,
        onTertiary = OnOchreTertiaryContainer,
        tertiaryContainer = OchreTertiary,
        onTertiaryContainer = OchreContainer,
        background = ObsidianBackground,
        onBackground = WarmOffWhiteInk,
        surface = NightCardSurface,
        onSurface = WarmOffWhiteInk,
        surfaceVariant = NightCardElevated,
        onSurfaceVariant = SilverSageInk,
        outline = DarkOutline
    )

    AccentStyle.GOLD -> darkColorScheme(
        primary = ChampagneGoldDark,
        onPrimary = OnChampagneGoldDark,
        primaryContainer = GoldContainerDark,
        onPrimaryContainer = OnGoldContainerDark,
        secondary = JadePrimaryDark,
        onSecondary = OnJadePrimaryDark,
        secondaryContainer = ForestContainerDark,
        onSecondaryContainer = OnForestContainerDark,
        tertiary = OchreContainer,
        onTertiary = OnOchreTertiaryContainer,
        tertiaryContainer = OchreTertiary,
        onTertiaryContainer = OchreContainer,
        background = Color(0xFF12100B),
        onBackground = WarmOffWhiteInk,
        surface = Color(0xFF1B1710),
        onSurface = WarmOffWhiteInk,
        surfaceVariant = Color(0xFF282217),
        onSurfaceVariant = Color(0xFFCBBFA5),
        outline = Color(0xFF423724)
    )

    AccentStyle.TEAL -> darkColorScheme(
        primary = Color(0xFFE8C476),
        onPrimary = Color(0xFF022A30),
        primaryContainer = Color(0xFF0D3D45),
        onPrimaryContainer = Color(0xFFBDF4FA),
        secondary = ChampagneGoldDark,
        onSecondary = OnChampagneGoldDark,
        secondaryContainer = GoldContainerDark,
        onSecondaryContainer = OnGoldContainerDark,
        tertiary = OchreContainer,
        onTertiary = OnOchreTertiaryContainer,
        tertiaryContainer = OchreTertiary,
        onTertiaryContainer = OchreContainer,
        background = Color(0xFF0A1417),
        onBackground = WarmOffWhiteInk,
        surface = Color(0xFF101F23),
        onSurface = WarmOffWhiteInk,
        surfaceVariant = Color(0xFF192E34),
        onSurfaceVariant = Color(0xFFA7BFC4),
        outline = Color(0xFF264047)
    )
}

val QuranAppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun QuranAppTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    accentStyle: AccentStyle = AccentStyle.EMERALD,
    isArabicUi: Boolean = true,
    /** Owner-set primary color from Firestore config/app; null = design default. */
    remotePrimary: Color? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    // Remembered: rebuilding ColorScheme/Typography on every recomposition gave
    // MaterialTheme new instances each time, invalidating the whole UI tree.
    val baseScheme = remember(themeMode, accentStyle, systemDark) {
        when (themeMode) {
            AppThemeMode.SYSTEM -> if (systemDark) buildDarkColors(accentStyle) else buildLightColors(accentStyle, sepia = false)
            AppThemeMode.LIGHT -> buildLightColors(accentStyle, sepia = false)
            AppThemeMode.SEPIA -> buildLightColors(accentStyle, sepia = true)
            AppThemeMode.DARK -> buildDarkColors(accentStyle)
        }
    }
    // Remote override touches only primary/onPrimary so the Noor
    // emerald/champagne system (containers, secondary, surfaces) stays intact.
    val colorScheme = remember(baseScheme, remotePrimary) {
        if (remotePrimary != null) {
            baseScheme.copy(primary = remotePrimary, onPrimary = Color.White)
        } else baseScheme
    }
    val typography = remember(isArabicUi) { typographyFor(isArabicUi) }

    CompositionLocalProvider(
        LocalAccentStyle provides accentStyle,
        // Default text color follows the theme background (was black on dark).
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = QuranAppShapes,
            content = content
        )
    }
}
