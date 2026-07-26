package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = NeonBlue,
    onPrimary = GamingBackground,
    primaryContainer = DeepPurple,
    onPrimaryContainer = TextPrimaryDark,
    secondary = ElectricPurple,
    onSecondary = TextPrimaryDark,
    secondaryContainer = GamingSurfaceVariant,
    onSecondaryContainer = NeonBlue,
    tertiary = AccentGold,
    onTertiary = GamingBackground,
    background = GamingBackground,
    onBackground = TextPrimaryDark,
    surface = GamingSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = GamingSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    error = RejectedRed,
    onError = TextPrimaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightSurface,
    primaryContainer = LightSecondary,
    onPrimaryContainer = LightSurface,
    secondary = LightSecondary,
    onSecondary = LightSurface,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightPrimary,
    tertiary = AccentGold,
    onTertiary = LightSurface,
    background = LightBackground,
    onBackground = GamingBackground,
    surface = LightSurface,
    onSurface = GamingBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    error = RejectedRed,
    onError = LightSurface
)

@Composable
fun SilentTopupTheme(
    darkTheme: Boolean = true, // Default to dark gaming theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
