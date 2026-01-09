package com.example.vibes.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Sistema de espaciado consistente para VibesApp
 * Basado en escala de 4dp para mantener alineación perfecta
 */
object VibesSpacing {
    // Espaciado base
    val none = 0.dp
    val xs = 4.dp       // Micro espacios entre elementos muy cercanos
    val sm = 8.dp       // Espacios pequeños (gaps en chips, badges)
    val md = 16.dp      // Espacios estándar (padding general)
    val lg = 24.dp      // Espacios grandes (separación de secciones)
    val xl = 32.dp      // Espacios extra grandes (hero sections)
    val xxl = 48.dp     // Espacios masivos (splash, onboarding)

    // Paddings específicos de componentes
    val cardPadding = 20.dp
    val cardInner = 16.dp
    val screenHorizontal = 20.dp
    val screenVertical = 16.dp
    val bottomBarPadding = 12.dp

    // Gaps para listas
    val listItemGap = 12.dp
    val chipGap = 8.dp
    val iconTextGap = 6.dp

    // Elevaciones
    val elevationSmall = 2.dp
    val elevationMedium = 4.dp
    val elevationLarge = 8.dp
    val elevationXLarge = 12.dp
}

/**
 * Sistema de esquinas redondeadas
 */
object VibesCorners {
    val none = 0.dp
    val small = 12.dp       // Chips, pequeños botones
    val medium = 20.dp      // Cards estándar
    val large = 28.dp       // Hero cards, modals
    val xLarge = 32.dp      // Bottom sheets
    val pill = 9999.dp      // Botones pill, tags
}

/**
 * Tamaños de iconos estandarizados
 */
object VibesIconSize {
    val small = 16.dp
    val medium = 20.dp
    val large = 24.dp
    val xLarge = 32.dp
    val hero = 48.dp
    val massive = 64.dp
}

/**
 * Tamaños de imágenes
 */
object VibesImageSize {
    val avatarSmall = 32.dp
    val avatarMedium = 48.dp
    val avatarLarge = 72.dp
    val thumbnailSmall = 56.dp
    val thumbnailMedium = 80.dp
    val concertCardHeight = 240.dp
    val heroImageHeight = 320.dp
}
