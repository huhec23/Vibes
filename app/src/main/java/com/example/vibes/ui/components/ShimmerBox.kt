package com.example.vibes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.theme.VibeGradients
import com.example.vibes.ui.utils.shimmer

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    gradient: Boolean = false
) {
    val shimmerColors = if (gradient) {
        // Gradient shimmer effect with neon colors
        listOf(
            VibeGradients.PurplePink.first().copy(alpha = 0.1f),
            VibeGradients.PurplePink.last().copy(alpha = 0.2f),
            VibeGradients.PurplePink.first().copy(alpha = 0.1f)
        )
    } else {
        // Standard shimmer effect
        val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
        listOf(
            surfaceColor.copy(alpha = 0.3f),
            surfaceColor.copy(alpha = 0.6f),
            surfaceColor.copy(alpha = 0.3f)
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .shimmer(colors = shimmerColors, durationMillis = 1200)
    )
}

@Composable
fun ConcertCardSkeleton(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            // Hero Image Shimmer
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                gradient = true
            )

            // Content area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Title shimmer
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(24.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Artist shimmer
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(18.dp),
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Date row shimmer
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(
                        modifier = Modifier.size(18.dp),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ShimmerBox(
                        modifier = Modifier
                            .width(120.dp)
                            .height(16.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Location row shimmer
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(
                        modifier = Modifier.size(18.dp),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ShimmerBox(
                        modifier = Modifier
                            .width(160.dp)
                            .height(16.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Button shimmer
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    gradient = true
                )
            }
        }
    }
}
