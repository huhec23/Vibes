package com.example.vibes.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.theme.VibesCorners
import com.example.vibes.ui.theme.VibesImageSize
import com.example.vibes.ui.theme.VibesSpacing
import com.example.vibes.ui.utils.rememberShimmerEffect

/**
 * Shimmer loading placeholder for ConcertCard
 */
@Composable
fun ConcertCardLoading(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerEffect()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VibesCorners.medium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(VibesImageSize.concertCardHeight)
                    .background(shimmer)
            )

            // Content placeholder
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(VibesSpacing.md)
            ) {
                // Title
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmer)
                )

                Spacer(modifier = Modifier.height(VibesSpacing.sm))

                // Artist
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmer)
                )

                Spacer(modifier = Modifier.height(VibesSpacing.md))

                // Date & Location
                repeat(2) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = VibesSpacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(shimmer)
                        )
                        Spacer(modifier = Modifier.width(VibesSpacing.iconTextGap))
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(shimmer)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(VibesSpacing.md))

                // Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(VibesCorners.medium))
                        .background(shimmer)
                )
            }
        }
    }
}

/**
 * Shimmer loading for small artist card
 */
@Composable
fun ArtistCardLoading(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerEffect()

    Column(
        modifier = modifier.width(120.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(shimmer)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.sm))

        // Name
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(shimmer)
        )
    }
}

/**
 * Shimmer loading for featured carousel item
 */
@Composable
fun FeaturedItemLoading(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerEffect()

    Box(
        modifier = modifier
            .width(300.dp)
            .height(400.dp)
            .clip(RoundedCornerShape(VibesCorners.large))
            .background(shimmer)
    )
}

/**
 * Profile header loading
 */
@Composable
fun ProfileHeaderLoading(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerEffect()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cover image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(shimmer)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.lg))

        // Profile picture
        Box(
            modifier = Modifier
                .size(VibesImageSize.avatarLarge)
                .clip(CircleShape)
                .background(shimmer)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.md))

        // Name
        Box(
            modifier = Modifier
                .width(150.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(shimmer)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.sm))

        // Bio
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(shimmer)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.lg))

        // Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(3) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmer)
                    )
                    Spacer(modifier = Modifier.height(VibesSpacing.xs))
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmer)
                    )
                }
            }
        }
    }
}

/**
 * Generic shimmer box
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: RoundedCornerShape = RoundedCornerShape(4.dp)
) {
    val shimmer = rememberShimmerEffect()
    Box(
        modifier = modifier
            .clip(cornerRadius)
            .background(shimmer)
    )
}
