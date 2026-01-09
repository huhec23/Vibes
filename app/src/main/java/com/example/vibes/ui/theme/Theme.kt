package com.example.vibes.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ElectricYellow,
    onPrimary = Color.Black,
    primaryContainer = ElectricYellow.copy(alpha = 0.2f),
    onPrimaryContainer = ElectricYellow,

    secondary = ElectricYellow,
    onSecondary = Color.Black,
    secondaryContainer = ElectricYellow.copy(alpha = 0.2f),
    onSecondaryContainer = ElectricYellow,

    tertiary = ElectricYellow,
    onTertiary = Color.Black,
    tertiaryContainer = ElectricYellow.copy(alpha = 0.2f),
    onTertiaryContainer = ElectricYellow,

    background = Color.Black,
    onBackground = Color.White,

    surface = Color(0xFF0A0A0A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Gray400,

    error = ErrorRed,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = NeonPurple.copy(alpha = 0.1f),
    onPrimaryContainer = NeonPurple,

    secondary = NeonPink,
    onSecondary = Color.White,
    secondaryContainer = NeonPink.copy(alpha = 0.1f),
    onSecondaryContainer = NeonPink,

    tertiary = ElectricCyan,
    onTertiary = Color.White,
    tertiaryContainer = ElectricCyan.copy(alpha = 0.1f),
    onTertiaryContainer = ElectricCyan,

    background = LightBackground,
    onBackground = Gray900,

    surface = LightSurface,
    onSurface = Gray900,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Gray600,

    error = ErrorRed,
    onError = Color.White,
)

@Composable
fun VibesTheme(
    darkTheme: Boolean = true, // SIEMPRE modo oscuro
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme // SIEMPRE usar tema oscuro

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Black.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}