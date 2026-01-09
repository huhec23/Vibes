package com.example.vibes.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Gradientes predefinidos para mantener consistencia visual en toda la app.
 * Tema: Negro con acentos amarillos
 */
object VibeGradients {
    // Amarillo dorado
    val GoldenYellow = Color(0xFFFFBF00)
    val DarkYellow = Color(0xFFD4A000)
    val BrightYellow = Color(0xFFFFD700)

    // Gradiente principal de la app (amarillo -> amarillo oscuro)
    val PurplePink = listOf(GoldenYellow, DarkYellow)

    // Gradiente secundario (también amarillo)
    val CyanPurple = listOf(BrightYellow, GoldenYellow)

    // Gradiente cálido
    val PinkYellow = listOf(GoldenYellow, BrightYellow)

    // Todos los gradientes usan amarillo para consistencia
    val OrangePink = listOf(GoldenYellow, DarkYellow)
    val CyanPink = listOf(BrightYellow, GoldenYellow)
    val Neon = listOf(BrightYellow, GoldenYellow, DarkYellow)
    val Sunset = listOf(BrightYellow, GoldenYellow, DarkYellow)
    val Ocean = listOf(GoldenYellow, DarkYellow)
    val LimeCyan = listOf(BrightYellow, GoldenYellow)
}
