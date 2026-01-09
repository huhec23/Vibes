package com.example.vibes.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.vibes.ui.theme.VibeGradients
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedGradientBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = VibeGradients.PurplePink,
    animated: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backgroundGradient")

    val offset by if (animated) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "gradientOffset"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset(
                        x = offset * 1000f,
                        y = offset * 500f
                    ),
                    end = Offset(
                        x = (1 - offset) * 1000f,
                        y = (1 - offset) * 500f
                    )
                )
            )
    )
}

@Composable
fun FloatingBubblesBackground(
    modifier: Modifier = Modifier,
    bubbleColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
    bubbleCount: Int = 8
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bubbles")

    val animatedValues = (0 until bubbleCount).map { index ->
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 3000 + (index * 500),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "bubble$index"
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        animatedValues.forEachIndexed { index, animatedValue ->
            val value = animatedValue.value
            drawBubble(
                index = index,
                progress = value,
                color = bubbleColor,
                totalBubbles = bubbleCount
            )
        }
    }
}

private fun DrawScope.drawBubble(
    index: Int,
    progress: Float,
    color: Color,
    totalBubbles: Int
) {
    val angle = (index * 360f / totalBubbles)
    val radius = 40f + (index * 20f)

    // Circular motion
    val x = size.width / 2 + cos(Math.toRadians((angle + progress * 360).toDouble())).toFloat() * (size.width / 3)
    val y = size.height / 2 + sin(Math.toRadians((angle + progress * 360).toDouble())).toFloat() * (size.height / 3)

    // Alpha variation
    val alpha = (0.3f + (1 - progress) * 0.4f).coerceIn(0f, 1f)

    drawCircle(
        color = color.copy(alpha = alpha),
        radius = radius,
        center = Offset(x, y)
    )
}

@Composable
fun WaveBackground(
    modifier: Modifier = Modifier,
    waveColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
    waveCount: Int = 3
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waves")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (i in 0 until waveCount) {
            drawWave(
                phase = phase + (i * 120f),
                amplitude = 40f + (i * 20f),
                frequency = 0.02f - (i * 0.005f),
                color = waveColor.copy(alpha = 0.2f - (i * 0.05f)),
                yOffset = size.height - 200f - (i * 100f)
            )
        }
    }
}

private fun DrawScope.drawWave(
    phase: Float,
    amplitude: Float,
    frequency: Float,
    color: Color,
    yOffset: Float
) {
    val path = androidx.compose.ui.graphics.Path()
    path.moveTo(0f, yOffset)

    for (x in 0..size.width.toInt() step 10) {
        val y = yOffset + amplitude * sin(Math.toRadians((x * frequency + phase).toDouble())).toFloat()
        path.lineTo(x.toFloat(), y)
    }

    path.lineTo(size.width, size.height)
    path.lineTo(0f, size.height)
    path.close()

    drawPath(
        path = path,
        color = color
    )
}
