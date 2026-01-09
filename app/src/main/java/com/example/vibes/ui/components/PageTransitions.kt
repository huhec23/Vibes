package com.example.vibes.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Transiciones de página personalizadas para navegación entre pantallas
 */

// Slide horizontal con fade
@OptIn(ExperimentalAnimationApi::class)
fun slideHorizontallyWithFade(): AnimatedContentTransitionScope<*>.() -> ContentTransform {
    return {
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Left,
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) togetherWith slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Left,
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeOut(
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        )
    }
}

// Scale con fade (para bottom navigation)
fun scaleWithFade(): ContentTransform {
    return (fadeIn(
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    ) + scaleIn(
        initialScale = 0.95f,
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )) togetherWith (fadeOut(
        animationSpec = tween(150, easing = FastOutSlowInEasing)
    ) + scaleOut(
        targetScale = 1.05f,
        animationSpec = tween(150, easing = FastOutSlowInEasing)
    ))
}

// Slide vertical con fade (para modales/dialogs)
fun slideVerticallyWithFade(): ContentTransform {
    return slideInVertically(
        initialOffsetY = { fullHeight -> fullHeight / 3 },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
    ) + fadeIn(
        animationSpec = tween(200)
    ) togetherWith slideOutVertically(
        targetOffsetY = { fullHeight -> fullHeight / 3 },
        animationSpec = tween(200)
    ) + fadeOut(
        animationSpec = tween(200)
    )
}

// Expandir desde centro (para cards expandiéndose)
fun expandFromCenter(): ContentTransform {
    return (fadeIn(
        animationSpec = tween(400, easing = FastOutSlowInEasing)
    ) + expandIn(
        expandFrom = Alignment.Center,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
    )) togetherWith (fadeOut(
        animationSpec = tween(200)
    ) + shrinkOut(
        shrinkTowards = Alignment.Center,
        animationSpec = tween(200)
    ))
}

// Crossfade simple
fun simpleCrossfade(): ContentTransform {
    return fadeIn(
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    ) togetherWith fadeOut(
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )
}

// Transición tipo "wave" - slide con rebote
fun waveTransition(): ContentTransform {
    return slideInVertically(
        initialOffsetY = { fullHeight -> fullHeight },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        )
    ) + fadeIn(
        animationSpec = tween(300)
    ) togetherWith slideOutVertically(
        targetOffsetY = { fullHeight -> -fullHeight },
        animationSpec = tween(300)
    ) + fadeOut(
        animationSpec = tween(300)
    )
}
