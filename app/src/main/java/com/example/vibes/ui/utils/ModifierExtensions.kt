package com.example.vibes.ui.utils

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Aplica un gradiente horizontal como background.
 */
fun Modifier.gradientBackground(
    colors: List<Color>,
    angle: Float = 0f
): Modifier = this.background(
    Brush.horizontalGradient(colors)
)

/**
 * Aplica un gradiente vertical como background.
 */
fun Modifier.verticalGradientBackground(
    colors: List<Color>
): Modifier = this.background(
    Brush.verticalGradient(colors)
)

/**
 * Aplica un efecto glassmorphism con fondo translúcido.
 * Nota: El blur real requiere renderScript o bibliotecas externas.
 * Esta es una aproximación con alpha.
 */
fun Modifier.glassmorphic(
    backgroundColor: Color = Color.White.copy(alpha = 0.1f),
    borderColor: Color = Color.White.copy(alpha = 0.2f),
    borderWidth: Dp = 1.dp
): Modifier = this
    .background(backgroundColor)
    .border(borderWidth, borderColor)

/**
 * Aplica una sombra coloreada simulada.
 * Nota: Compose no soporta sombras coloreadas nativamente.
 * Esta es una aproximación visual.
 */
fun Modifier.coloredShadow(
    color: Color,
    alpha: Float = 0.3f,
    offsetY: Dp = 8.dp,
    offsetX: Dp = 0.dp
): Modifier = this.drawBehind {
    val shadowColor = color.copy(alpha = alpha)
    drawCircle(
        color = shadowColor,
        radius = size.minDimension / 2,
        center = Offset(
            x = size.width / 2 + offsetX.toPx(),
            y = size.height / 2 + offsetY.toPx()
        )
    )
}

/**
 * Aplica un borde con gradiente animado.
 */
fun Modifier.animatedBorderGradient(
    colors: List<Color>,
    width: Dp = 2.dp,
    durationMillis: Int = 2000
): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "border")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    this.border(
        width = width,
        brush = Brush.horizontalGradient(
            colors = colors,
            startX = offset * 1000f,
            endX = offset * 1000f + 500f
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

/**
 * Aplica un efecto shimmer (loading skeleton).
 */
fun Modifier.shimmer(
    colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.3f),
        Color.LightGray.copy(alpha = 0.5f),
        Color.LightGray.copy(alpha = 0.3f)
    ),
    durationMillis: Int = 1000
): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val offset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    this.background(
        Brush.horizontalGradient(
            colors = colors,
            startX = offset * 1000f,
            endX = offset * 1000f + 500f
        )
    )
}
