package com.example.vibes.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.theme.VibeGradients
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VibesRefreshIndicator(
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    gradient: List<Color> = VibeGradients.PurplePink
) {
    val infiniteTransition = rememberInfiniteTransition(label = "refresh")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    if (isRefreshing) {
        Box(
            modifier = modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(48.dp)) {
                // Outer rotating ring
                drawCircularProgressRing(
                    rotation = rotation,
                    gradient = gradient,
                    strokeWidth = 4.dp.toPx(),
                    scale = pulseScale
                )

                // Inner pulsing dots
                drawPulsingDots(
                    rotation = rotation,
                    gradient = gradient,
                    scale = pulseScale
                )
            }
        }
    }
}

private fun DrawScope.drawCircularProgressRing(
    rotation: Float,
    gradient: List<Color>,
    strokeWidth: Float,
    scale: Float
) {
    val brush = Brush.sweepGradient(
        colors = gradient + gradient.first()
    )

    drawCircle(
        brush = brush,
        radius = (size.minDimension / 2) * scale * 0.8f,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )
    )
}

private fun DrawScope.drawPulsingDots(
    rotation: Float,
    gradient: List<Color>,
    scale: Float
) {
    val numDots = 8
    val radius = (size.minDimension / 2) * 0.5f

    for (i in 0 until numDots) {
        val angle = (rotation + (i * 360f / numDots)) % 360f
        val radians = Math.toRadians(angle.toDouble())

        val x = center.x + cos(radians).toFloat() * radius
        val y = center.y + sin(radians).toFloat() * radius

        // Alternate colors from gradient
        val color = if (i % 2 == 0) gradient.first() else gradient.last()

        // Alpha decreases for dots further from the "front"
        val alpha = (1f - (i.toFloat() / numDots)) * 0.8f + 0.2f

        drawCircle(
            color = color.copy(alpha = alpha),
            radius = 3.dp.toPx() * scale,
            center = androidx.compose.ui.geometry.Offset(x, y)
        )
    }
}

@Composable
fun MusicWaveRefreshIndicator(
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveRefresh")

    // Precalculate all bar heights
    val numBars = 5
    val barHeights = (0 until numBars).map { i ->
        val phase = i * 0.3f
        infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 600,
                    delayMillis = (phase * 200).toInt(),
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        )
    }

    if (isRefreshing) {
        Box(
            modifier = modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(48.dp)) {
                val barWidth = size.width / (numBars * 2)
                val spacing = barWidth

                barHeights.forEachIndexed { i, heightState ->
                    val height = heightState.value
                    val x = (barWidth + spacing) * i + spacing
                    val barHeight = size.height * height

                    drawRoundRect(
                        color = color,
                        topLeft = androidx.compose.ui.geometry.Offset(
                            x = x,
                            y = (size.height - barHeight) / 2
                        ),
                        size = androidx.compose.ui.geometry.Size(
                            width = barWidth,
                            height = barHeight
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2)
                    )
                }
            }
        }
    }
}
