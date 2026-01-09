package com.example.vibes.ui.utils

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.absoluteValue

/**
 * Shimmer effect para loading states
 */
@Composable
fun rememberShimmerEffect(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    return Brush.linearGradient(
        colors = listOf(
            Color.LightGray.copy(alpha = 0.3f),
            Color.LightGray.copy(alpha = 0.5f),
            Color.LightGray.copy(alpha = 0.3f),
        ),
        start = Offset(translateAnim - 500f, translateAnim - 500f),
        end = Offset(translateAnim, translateAnim)
    )
}

/**
 * Pulsing animation para badges y notifications
 */
@Composable
fun rememberPulsingScale(
    minScale: Float = 0.95f,
    maxScale: Float = 1.05f,
    durationMillis: Int = 1000
): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
    return infiniteTransition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsingScale"
    ).value
}

/**
 * Swipe to reveal actions
 */
fun Modifier.swipeable(
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeRight: (() -> Unit)? = null,
    threshold: Dp = 100.dp
): Modifier = composed {
    var offsetX by remember { mutableStateOf(0f) }

    pointerInput(Unit) {
        detectHorizontalDragGestures(
            onDragEnd = {
                when {
                    offsetX > threshold.toPx() && onSwipeRight != null -> {
                        onSwipeRight()
                    }
                    offsetX < -threshold.toPx() && onSwipeLeft != null -> {
                        onSwipeLeft()
                    }
                }
                offsetX = 0f
            },
            onHorizontalDrag = { _, dragAmount ->
                offsetX += dragAmount
            }
        )
    }
}

/**
 * Gradient border effect
 */
fun Modifier.gradientBorder(
    gradient: List<Color>,
    width: Dp = 2.dp,
    cornerRadius: Dp = 0.dp
): Modifier = composed {
    drawBehind {
        val brush = Brush.linearGradient(gradient)
        drawRoundRect(
            brush = brush,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx())
        )
    }
}

/**
 * Animated gradient background
 */
@Composable
fun rememberAnimatedGradient(
    colors: List<Color>,
    durationMillis: Int = 3000
): Brush {
    val infiniteTransition = rememberInfiniteTransition(label = "gradientAnimation")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientOffset"
    )

    return Brush.linearGradient(
        colors = colors,
        start = Offset(offset * 1000f, offset * 1000f),
        end = Offset((1f - offset) * 1000f, (1f - offset) * 1000f)
    )
}

/**
 * Bounce animation
 */
@Composable
fun rememberBounceAnimation(
    initialValue: Float = 0f,
    targetValue: Float = 1f,
    trigger: Boolean
): Float {
    return animateFloatAsState(
        targetValue = if (trigger) targetValue else initialValue,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    ).value
}

/**
 * Shake animation (para errores)
 */
@Composable
fun rememberShakeAnimation(trigger: Boolean): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val shake by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (trigger) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(50),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shakeOffset"
    )
    return shake
}

/**
 * Format distance in km/m
 */
fun formatDistance(distanceInKm: Double): String {
    return when {
        distanceInKm < 0.1 -> "${(distanceInKm * 1000).toInt()} m"
        distanceInKm < 1.0 -> String.format("%.1f km", distanceInKm)
        else -> String.format("%.1f km", distanceInKm)
    }
}

/**
 * Format attendee count
 */
fun formatAttendeeCount(count: Int): String {
    return when {
        count < 1000 -> count.toString()
        count < 10000 -> String.format("%.1fK", count / 1000.0)
        else -> String.format("%dK", count / 1000)
    }
}

/**
 * Format price
 */
fun formatPrice(price: Double?): String {
    return if (price == null || price == 0.0) {
        "Free"
    } else {
        "$${price.toInt()}"
    }
}
