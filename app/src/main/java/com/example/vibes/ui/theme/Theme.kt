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
    primary = VibePurple,
    onPrimary = Color.White,
    primaryContainer = VibePurple.copy(alpha = 0.3f),
    onPrimaryContainer = VibePurple,

    secondary = VibePink,
    onSecondary = Color.White,
    secondaryContainer = VibePink.copy(alpha = 0.3f),
    onSecondaryContainer = VibePink,

    tertiary = VibeCyan,
    onTertiary = Color.Black,
    tertiaryContainer = VibeCyan.copy(alpha = 0.3f),
    onTertiaryContainer = VibeCyan,

    background = VibeDarkBackground,
    onBackground = Color.White,

    surface = VibeDarkSurface,
    onSurface = Color.White,
    surfaceVariant = VibeDarkSurfaceVariant,
    onSurfaceVariant = Gray400,

    error = Color(0xFFFF5252),
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = VibePurple,
    onPrimary = Color.White,
    primaryContainer = VibePurple.copy(alpha = 0.1f),
    onPrimaryContainer = VibePurple,

    secondary = VibePink,
    onSecondary = Color.White,
    secondaryContainer = VibePink.copy(alpha = 0.1f),
    onSecondaryContainer = VibePink,

    tertiary = VibeCyan,
    onTertiary = Color.White,
    tertiaryContainer = VibeCyan.copy(alpha = 0.1f),
    onTertiaryContainer = VibeCyan,

    background = VibeLightBackground,
    onBackground = Gray900,

    surface = VibeLightSurface,
    onSurface = Gray900,
    surfaceVariant = VibeLightSurfaceVariant,
    onSurfaceVariant = Gray600,

    error = Color(0xFFD32F2F),
    onError = Color.White,
)

@Composable
fun VibesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}