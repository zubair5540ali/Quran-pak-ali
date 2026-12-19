package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

data class SakinahExtraColors(
    val gold: Color,
    val goldDeep: Color,
    val goldSoft: Color,
    val emerald: Color,
    val emeraldDeep: Color,
    val cardBorder: Color,
    val subtleText: Color,
    val navBarBg: Color,
    val isDark: Boolean
)

val LocalSakinahColors = staticCompositionLocalOf {
    SakinahExtraColors(
        gold = GoldPrimary,
        goldDeep = GoldDeep,
        goldSoft = GoldSoft,
        emerald = EmeraldBright,
        emeraldDeep = EmeraldDeep,
        cardBorder = ObsidianBorder,
        subtleText = TextTertiaryDark,
        navBarBg = Color(0xFF0C1016),
        isDark = true
    )
}

private val SakinahDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = GoldSoft,
    onPrimaryContainer = GoldText,
    secondary = EmeraldBright,
    onSecondary = ObsidianBg,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = Color(0xFFC3F5DF),
    tertiary = QuickSky,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1E252F),
    error = ErrorRed,
    onError = Color.White
)

private val SakinahLightColorScheme = lightColorScheme(
    primary = GoldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldLightSoft,
    onPrimaryContainer = Color(0xFF543A06),
    secondary = EmeraldLightPrimary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldLightSoft,
    onSecondaryContainer = Color(0xFF053D29),
    tertiary = Color(0xFF1C6BB5),
    background = ParchmentBg,
    onBackground = TextPrimaryLight,
    surface = ParchmentSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    outline = ParchmentBorder,
    outlineVariant = Color(0xFFEAE3D5),
    error = ErrorRed,
    onError = Color.White
)

val SakinahShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SakinahTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SakinahDarkColorScheme else SakinahLightColorScheme
    val extras = if (darkTheme) {
        SakinahExtraColors(
            gold = GoldPrimary,
            goldDeep = GoldDeep,
            goldSoft = GoldSoft,
            emerald = EmeraldBright,
            emeraldDeep = EmeraldDeep,
            cardBorder = ObsidianBorder,
            subtleText = TextTertiaryDark,
            navBarBg = Color(0xFF0B0F15),
            isDark = true
        )
    } else {
        SakinahExtraColors(
            gold = GoldLightPrimary,
            goldDeep = GoldDeep,
            goldSoft = GoldLightSoft,
            emerald = EmeraldLightPrimary,
            emeraldDeep = EmeraldLightSoft,
            cardBorder = ParchmentBorder,
            subtleText = TextTertiaryLight,
            navBarBg = Color(0xFFFFFDF8),
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
        }
    }

    CompositionLocalProvider(LocalSakinahColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakinahTypography,
            shapes = SakinahShapes,
            content = content
        )
    }
}
