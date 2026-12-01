package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ObservatoryDarkColorScheme = darkColorScheme(
    primary = AccretionGold,
    onPrimary = VoidBlack,
    primaryContainer = AccretionDeep,
    onPrimaryContainer = AccretionAmber,
    secondary = SolarOrange,
    onSecondary = VoidBlack,
    secondaryContainer = SolarDeep,
    onSecondaryContainer = AccretionAmber,
    tertiary = StarlightBlue,
    onTertiary = VoidBlack,
    tertiaryContainer = StarlightDeep,
    onTertiaryContainer = StarWhite,
    background = VoidBlack,
    onBackground = StarWhite,
    surface = DeepSpace,
    onSurface = StarWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = NebulaMist,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepSpace,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = Color(0xFF232D42),
    outline = HorizonBorder,
    outlineVariant = Color(0xFF1C2436)
)

private val ObservatoryLightColorScheme = lightColorScheme(
    primary = AmberInk,
    onPrimary = Color.White,
    primaryContainer = AmberSoft,
    onPrimaryContainer = Color(0xFF451A03),
    secondary = SolarOrange,
    onSecondary = Color.White,
    tertiary = Color(0xFF1D4ED8),
    onTertiary = Color.White,
    background = PaperLight,
    onBackground = InkDark,
    surface = CardLight,
    onSurface = InkDark,
    surfaceVariant = CardLightElevated,
    onSurfaceVariant = InkMuted,
    outline = BorderLight,
    outlineVariant = Color(0xFFE7E2D8)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AgujeroNegroTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObservatoryDarkColorScheme else ObservatoryLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
