package com.example.vibes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.vibes.ui.theme.*
import com.example.vibes.ui.utils.formatAttendeeCount

/**
 * Friends activity feed item
 */
@Composable
fun FriendActivityCard(
    activity: FriendActivity,
    onUserClick: () -> Unit,
    onConcertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onConcertClick),
        shape = RoundedCornerShape(VibesCorners.medium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(VibesSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // User avatar
            AsyncImage(
                model = activity.userAvatar,
                contentDescription = activity.userName,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onUserClick),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(VibesSpacing.md))

            // Content
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = activity.userName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "is going to",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = activity.concertName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = activity.timeAgo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Concert thumbnail
            AsyncImage(
                model = activity.concertImage,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(VibesCorners.small)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

/**
 * Friends going to concert - horizontal avatars
 */
@Composable
fun FriendsGoingRow(
    friends: List<Friend>,
    totalGoing: Int,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar stack
        Row(
            horizontalArrangement = Arrangement.spacedBy((-12).dp)
        ) {
            friends.take(3).forEach { friend ->
                AsyncImage(
                    model = friend.avatarUrl,
                    contentDescription = friend.name,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.width(VibesSpacing.sm))

        TextButton(onClick = onSeeAllClick) {
            Text(
                text = if (totalGoing > 3) {
                    "${friends.take(2).joinToString(", ") { it.name.split(" ").first() }} and ${totalGoing - 2} others"
                } else {
                    friends.joinToString(", ") { it.name.split(" ").first() }
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/**
 * Quick action chips (This Week, Near Me, etc)
 */
@Composable
fun QuickActionRow(
    actions: List<QuickAction>,
    onActionClick: (QuickAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(VibesSpacing.sm),
        contentPadding = PaddingValues(horizontal = VibesSpacing.screenHorizontal)
    ) {
        items(actions) { action ->
            QuickActionChip(
                action = action,
                onClick = { onActionClick(action) }
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    action: QuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(VibesCorners.medium),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(VibesCorners.medium))
                .background(
                    Brush.linearGradient(action.gradient)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Section header with see all button
 */
@Composable
fun SectionHeader(
    title: String,
    onSeeAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = VibesSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (onSeeAllClick != null) {
            TextButton(onClick = onSeeAllClick) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("See All")
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * User stats row (for profile or user cards)
 */
@Composable
fun UserStatsRow(
    eventsCount: Int,
    friendsCount: Int,
    artistsCount: Int,
    onEventsClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onArtistsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(
            count = eventsCount,
            label = "Events",
            onClick = onEventsClick
        )
        StatItem(
            count = friendsCount,
            label = "Friends",
            onClick = onFriendsClick
        )
        StatItem(
            count = artistsCount,
            label = "Artists",
            onClick = onArtistsClick
        )
    }
}

@Composable
private fun StatItem(
    count: Int,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = formatAttendeeCount(count),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Data classes
data class FriendActivity(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val concertId: String,
    val concertName: String,
    val concertImage: String,
    val timeAgo: String
)

data class Friend(
    val id: String,
    val name: String,
    val avatarUrl: String
)

data class QuickAction(
    val id: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val gradient: List<Color>
)

// Default quick actions
val defaultQuickActions = listOf(
    QuickAction(
        id = "near_me",
        label = "Near Me",
        icon = Icons.Default.LocationOn,
        gradient = VibeGradients.CyanPurple
    ),
    QuickAction(
        id = "spotify",
        label = "Spotify Picks",
        icon = Icons.Default.MusicNote,
        gradient = VibeGradients.PurplePink
    ),
    QuickAction(
        id = "trending",
        label = "Trending",
        icon = Icons.Default.TrendingUp,
        gradient = VibeGradients.PinkYellow
    ),
    QuickAction(
        id = "this_week",
        label = "This Week",
        icon = Icons.Default.CalendarToday,
        gradient = VibeGradients.OrangePink
    )
)
