package com.example.vibes.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vibes.ui.theme.*
import com.example.vibes.ui.utils.animateBounce
import com.example.vibes.ui.utils.animateGradientOffset
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }
    var startBounce by remember { mutableStateOf(false) }

    // Gradient animation
    val gradientOffset by animateGradientOffset(durationMillis = 3000)

    // Bounce animation para el logo
    val bounceScale by animateBounce(trigger = startBounce)

    // Fade in para el texto
    val textAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "text_fade"
    )

    // Fade in para el tagline (con más delay)
    val taglineAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 600,
            easing = FastOutSlowInEasing
        ),
        label = "tagline_fade"
    )

    // Efecto para iniciar animaciones y navegar
    LaunchedEffect(Unit) {
        startAnimation = true
        delay(500)
        startBounce = true
        delay(2000) // 2.5 segundos total
        onNavigateToLogin()
    }

    // Animated gradient background
    val gradientColors = listOf(
        NeonPurple,
        NeonPink,
        ElectricCyan,
        NeonPurple
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, gradientOffset * 1000f),
                    end = Offset(1000f, gradientOffset * 1000f + 1000f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Floating particles background
        FloatingParticles()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo con bounce animation y glow effect
            Box(
                modifier = Modifier.scale(bounceScale),
                contentAlignment = Alignment.Center
            ) {
                // Glow effect behind emoji
                Text(
                    text = "🎵",
                    fontSize = 100.sp,
                    modifier = Modifier
                        .alpha(0.3f)
                        .blur(20.dp)
                )
                Text(
                    text = "🎵",
                    fontSize = 100.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nombre de la app con scale animation
            val titleScale by animateFloatAsState(
                targetValue = if (startAnimation) 1f else 0.8f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "titleScale"
            )

            Text(
                text = "Vibes",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 56.sp
                ),
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier
                    .alpha(textAlpha)
                    .scale(titleScale)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tagline con slide up animation
            val taglineOffset by animateDpAsState(
                targetValue = if (startAnimation) 0.dp else 20.dp,
                animationSpec = tween(
                    durationMillis = 800,
                    delayMillis = 600,
                    easing = FastOutSlowInEasing
                ),
                label = "taglineOffset"
            )

            Text(
                text = "Encuentra tu vibe",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .alpha(taglineAlpha)
                    .offset(y = taglineOffset)
            )
        }
    }
}

@Composable
private fun FloatingParticles() {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")

    val particleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleProgress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw multiple floating particles
        for (i in 0 until 20) {
            drawFloatingParticle(
                index = i,
                progress = particleProgress,
                totalParticles = 20
            )
        }
    }
}

private fun DrawScope.drawFloatingParticle(
    index: Int,
    progress: Float,
    totalParticles: Int
) {
    val angle = (index * 360f / totalParticles)
    val adjustedProgress = (progress + (index.toFloat() / totalParticles)) % 1f

    // Circular motion with varying radius
    val radiusMultiplier = 0.3f + (index % 3) * 0.2f
    val x = size.width / 2 + cos(Math.toRadians((angle + adjustedProgress * 360).toDouble())).toFloat() *
            (size.width * radiusMultiplier)
    val y = size.height / 2 + sin(Math.toRadians((angle + adjustedProgress * 360).toDouble())).toFloat() *
            (size.height * radiusMultiplier)

    // Size variation
    val particleSize = 4f + (index % 4) * 2f

    // Alpha variation based on progress
    val alpha = (0.2f + (1 - adjustedProgress) * 0.3f).coerceIn(0f, 1f)

    drawCircle(
        color = Color.White.copy(alpha = alpha),
        radius = particleSize,
        center = Offset(x, y)
    )
}