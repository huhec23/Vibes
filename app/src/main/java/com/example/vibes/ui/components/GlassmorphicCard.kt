package com.example.vibes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.utils.coloredShadow

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
    borderGradient: List<Color>? = null,
    borderWidth: Dp = 1.5.dp,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 4.dp,
    blurRadius: Dp = 0.dp,
    shadowColor: Color? = null,
    shadowAlpha: Float = 0.2f,
    content: @Composable () -> Unit
) {
    val cardModifier = if (shadowColor != null) {
        modifier.coloredShadow(
            color = shadowColor,
            alpha = shadowAlpha,
            offsetY = 8.dp
        )
    } else {
        modifier
    }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation
        )
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(cornerRadius))
                .then(
                    if (blurRadius > 0.dp) {
                        Modifier.blur(blurRadius)
                    } else {
                        Modifier
                    }
                )
                .background(backgroundColor)
                .then(
                    if (borderGradient != null) {
                        Modifier.border(
                            width = borderWidth,
                            brush = Brush.linearGradient(borderGradient),
                            shape = RoundedCornerShape(cornerRadius)
                        )
                    } else {
                        Modifier.border(
                            width = borderWidth,
                            color = Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(cornerRadius)
                        )
                    }
                )
                .padding(16.dp)
        ) {
            content()
        }
    }
}
