package com.example.vibes.ui.utils

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animación de scale para botones (efecto de press).
 */
@Composable
fun animateButtonScale(pressed: Boolean): State<Float> {
    return animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "buttonScale"
    )
}

/**
 * Animación de offset para gradientes (efecto de movimiento).
 */
@Composable
fun animateGradientOffset(durationMillis: Int = 3000): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    return infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientOffset"
    )
}

/**
 * Animación de fade in con delay opcional.
 */
@Composable
fun animateFadeIn(delay: Int = 0): State<Float> {
    return animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = delay,
            easing = FastOutSlowInEasing
        ),
        label = "fadeIn"
    )
}

/**
 * Animación de slide up desde abajo.
 */
@Composable
fun animateSlideUp(delay: Int = 0): State<Dp> {
    return animateDpAsState(
        targetValue = 0.dp,
        animationSpec = tween(
            durationMillis = 500,
            delayMillis = delay,
            easing = FastOutSlowInEasing
        ),
        label = "slideUp"
    )
}

/**
 * Animación de pulsing (scale repetitivo).
 */
@Composable
fun animatePulsing(enabled: Boolean = true): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
    return if (enabled) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulsingScale"
        )
    } else {
        animateFloatAsState(targetValue = 1f, label = "static")
    }
}

/**
 * Animación de shimmer (para loading skeletons).
 */
@Composable
fun animateShimmer(): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    return infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerPosition"
    )
}

/**
 * Animación de bounce (rebote).
 */
@Composable
fun animateBounce(trigger: Boolean): State<Float> {
    return animateFloatAsState(
        targetValue = if (trigger) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    )
}

/**
 * Animación de wave (ola) para efectos de superficie.
 */
@Composable
fun animateWave(): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    return infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveRotation"
    )
}

/**
 * Animación de glowing (resplandor pulsante).
 */
@Composable
fun animateGlow(enabled: Boolean = true): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    return if (enabled) {
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowAlpha"
        )
    } else {
        animateFloatAsState(targetValue = 0f, label = "noGlow")
    }
}

/**
 * Animación de entrada desde la derecha (para navegación).
 */
val EnterTransition = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(300, easing = FastOutSlowInEasing)
) + fadeIn(
    animationSpec = tween(300)
)

/**
 * Animación de salida hacia la izquierda (para navegación).
 */
val ExitTransition = slideOutHorizontally(
    targetOffsetX = { -it / 2 },
    animationSpec = tween(300, easing = FastOutSlowInEasing)
) + fadeOut(
    animationSpec = tween(300)
)

/**
 * Animación de entrada desde la izquierda (para navegación hacia atrás).
 */
val PopEnterTransition = slideInHorizontally(
    initialOffsetX = { -it / 2 },
    animationSpec = tween(300, easing = FastOutSlowInEasing)
) + fadeIn(
    animationSpec = tween(300)
)

/**
 * Animación de salida hacia la derecha (para navegación hacia atrás).
 */
val PopExitTransition = slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(300, easing = FastOutSlowInEasing)
) + fadeOut(
    animationSpec = tween(300)
)
