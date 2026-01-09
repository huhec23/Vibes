package com.example.vibes.ui.screens.concert

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.vibes.data.model.Concert
import com.example.vibes.ui.components.*
import com.example.vibes.ui.theme.*
import com.example.vibes.ui.utils.coloredShadow
import com.example.vibes.viewmodel.ConcertViewModel

enum class DetailTab {
    ABOUT, LINEUP, FRIENDS, MAP
}

/**
 * Enhanced Concert Detail Screen with tabs, parallax, and premium features
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedConcertDetailScreen(
    concertId: String,
    onNavigateBack: () -> Unit,
    concertViewModel: ConcertViewModel = viewModel()
) {
    val uiState by concertViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(DetailTab.ABOUT) }

    // Cargar detalles del concierto
    LaunchedEffect(concertId) {
        if (uiState.selectedConcert == null || uiState.selectedConcert?.id != concertId) {
            concertViewModel.loadConcertById(concertId)
        }
    }

    val concert = uiState.selectedConcert
    val isUserAttending = concert?.let { concertViewModel.isUserAttending(it.id) } ?: false

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading && concert == null -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            uiState.errorMessage != null && concert == null -> {
                ErrorState(
                    message = uiState.errorMessage ?: "Unknown error",
                    onRetry = { concertViewModel.loadConcertById(concertId) },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            concert != null -> {
                ConcertDetailContent(
                    concert = concert,
                    isUserAttending = isUserAttending,
                    attendeesCount = uiState.attendeesCount,
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onNavigateBack = onNavigateBack,
                    onToggleAttendance = {
                        if (isUserAttending) {
                            concertViewModel.cancelAttendance(concert.id)
                        } else {
                            concertViewModel.markAttendance(concert.id)
                        }
                    },
                    onShareClick = {
                        shareConcert(context, concert.name, concert.ticketUrl)
                    },
                    context = context
                )
            }
        }
    }
}

@Composable
private fun ConcertDetailContent(
    concert: Concert,
    isUserAttending: Boolean,
    attendeesCount: Int,
    selectedTab: DetailTab,
    onTabSelected: (DetailTab) -> Unit,
    onNavigateBack: () -> Unit,
    onToggleAttendance: () -> Unit,
    onShareClick: () -> Unit,
    context: Context
) {
    var scrollOffset by remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Hero Image with Parallax
            item {
                ParallaxHeroImage(
                    imageUrl = concert.imageUrl,
                    scrollOffset = scrollOffset,
                    genre = concert.genre
                )
            }

            // Quick Info Card (floating)
            item {
                QuickInfoCard(
                    concert = concert,
                    attendeesCount = attendeesCount,
                    isUserAttending = isUserAttending,
                    onToggleAttendance = onToggleAttendance,
                    modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                )
            }

            // Tabs
            item {
                DetailTabs(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                    modifier = Modifier.padding(
                        horizontal = VibesSpacing.screenHorizontal,
                        vertical = VibesSpacing.lg
                    )
                )
            }

            // Tab Content
            when (selectedTab) {
                DetailTab.ABOUT -> {
                    item {
                        AboutContent(
                            concert = concert,
                            modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                        )
                    }
                }
                DetailTab.LINEUP -> {
                    item {
                        LineupContent(
                            mainArtist = concert.artistName,
                            supportingActs = listOf("Opening Act 1", "Opening Act 2"), // TODO: Real data
                            modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                        )
                    }
                }
                DetailTab.FRIENDS -> {
                    item {
                        FriendsContent(
                            friendsGoing = emptyList(), // TODO: Real data
                            modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                        )
                    }
                }
                DetailTab.MAP -> {
                    item {
                        MapContent(
                            concert = concert,
                            modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                        )
                    }
                }
            }

            // Tickets Section
            item {
                Spacer(modifier = Modifier.height(VibesSpacing.xl))
                TicketsSection(
                    ticketUrl = concert.ticketUrl,
                    priceRange = null, // TODO: Add priceRange to Concert model
                    context = context,
                    modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                )
            }
        }

        // Floating Action Buttons (Back, Share, Save)
        FloatingActions(
            onBackClick = onNavigateBack,
            onShareClick = onShareClick,
            isSaved = isUserAttending,
            onSaveClick = onToggleAttendance,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(VibesSpacing.md)
        )
    }
}

@Composable
private fun ParallaxHeroImage(
    imageUrl: String,
    scrollOffset: Float,
    genre: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .graphicsLayer {
                translationY = scrollOffset * 0.5f
            }
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.2f),
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
        )

        // Genre badge
        if (genre.isNotEmpty()) {
            PillTag(
                text = genre,
                gradient = VibeGradients.CyanPurple,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(VibesSpacing.md)
            )
        }
    }
}

@Composable
private fun QuickInfoCard(
    concert: Concert,
    attendeesCount: Int,
    isUserAttending: Boolean,
    onToggleAttendance: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(
        modifier = modifier.offset(y = (-40).dp),
        backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        borderGradient = VibeGradients.PurplePink,
        shadowColor = MaterialTheme.colorScheme.primary,
        shadowAlpha = 0.3f
    ) {
        Column {
            Text(
                text = concert.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(VibesSpacing.xs))

            Text(
                text = concert.artistName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(VibesSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VibesSpacing.md)
            ) {
                // Going button
                GradientButton(
                    text = if (isUserAttending) "Going ✓" else "Mark as Going",
                    onClick = onToggleAttendance,
                    gradient = if (isUserAttending) VibeGradients.PurplePink else VibeGradients.CyanPurple,
                    modifier = Modifier.weight(1f)
                )

                // Chat button
                OutlinedButton(
                    onClick = { /* TODO: Open chat */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(VibesSpacing.xs))
                    Text("Chat")
                }
            }

            if (attendeesCount > 0) {
                Spacer(modifier = Modifier.height(VibesSpacing.md))
                Text(
                    text = "${com.example.vibes.ui.utils.formatAttendeeCount(attendeesCount)} people going",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DetailTabs(
    selectedTab: DetailTab,
    onTabSelected: (DetailTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VibesSpacing.sm)
    ) {
        DetailTab.values().forEach { tab ->
            TabChip(
                label = tab.name.lowercase().capitalize(),
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(VibesCorners.medium),
        color = if (selected) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (selected) {
                        Modifier.background(
                            Brush.linearGradient(VibeGradients.PurplePink)
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutContent(
    concert: Concert,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        InfoRow(
            icon = Icons.Default.CalendarToday,
            label = "Date & Time",
            value = formatDate(concert.date, concert.time)
        )

        Spacer(modifier = Modifier.height(VibesSpacing.md))

        InfoRow(
            icon = Icons.Default.LocationOn,
            label = "Venue",
            value = "${concert.venueName}\n${concert.city}"
        )

        Spacer(modifier = Modifier.height(VibesSpacing.md))

        InfoRow(
            icon = Icons.Default.MusicNote,
            label = "Genre",
            value = concert.genre
        )

        // Description (if available)
        if (concert.genre.isNotEmpty()) { // TODO: Use real description field
            Spacer(modifier = Modifier.height(VibesSpacing.lg))
            Text(
                text = "About this event",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(VibesSpacing.sm))
            Text(
                text = "Experience an unforgettable night with ${concert.artistName}. This tour promises to deliver incredible energy and amazing music.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LineupContent(
    mainArtist: String,
    supportingActs: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Headliner",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(VibesSpacing.sm))
        ArtistItem(name = mainArtist, isHeadliner = true)

        if (supportingActs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(VibesSpacing.lg))
            Text(
                text = "Supporting Acts",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(VibesSpacing.sm))

            supportingActs.forEach { artist ->
                ArtistItem(name = artist, isHeadliner = false)
                Spacer(modifier = Modifier.height(VibesSpacing.sm))
            }
        }
    }
}

@Composable
private fun ArtistItem(
    name: String,
    isHeadliner: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VibesCorners.medium))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(VibesSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = if (isHeadliner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(VibesSpacing.md))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isHeadliner) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun FriendsContent(
    friendsGoing: List<Friend>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (friendsGoing.isEmpty()) {
            Text(
                text = "None of your friends are going yet.\nBe the first to mark as going!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = VibesSpacing.xl)
            )
        } else {
            friendsGoing.forEach { friend ->
                FriendItem(friend)
                Spacer(modifier = Modifier.height(VibesSpacing.sm))
            }
        }
    }
}

@Composable
private fun FriendItem(friend: Friend) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VibesCorners.medium))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(VibesSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = friend.avatarUrl,
            contentDescription = friend.name,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(VibesSpacing.md))
        Text(
            text = friend.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun MapContent(
    concert: Concert,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Map component (placeholder)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(VibesCorners.medium))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            // TODO: Add VenueMap component with correct parameters
            // VenueMap(latitude = concert.latitude, longitude = concert.longitude, venueName = concert.venueName)
            Text(
                text = "${concert.venueName}\n${concert.city}",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(VibesSpacing.md))

        OutlinedButton(
            onClick = { /* TODO: Open in maps */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Directions, contentDescription = null)
            Spacer(modifier = Modifier.width(VibesSpacing.sm))
            Text("Get Directions")
        }
    }
}

@Composable
private fun TicketsSection(
    ticketUrl: String,
    priceRange: String?,
    context: Context,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Tickets",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(VibesSpacing.md))

        if (priceRange != null) {
            Text(
                text = priceRange,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(VibesSpacing.md))
        }

        GradientButton(
            text = "Buy Tickets",
            onClick = {
                if (ticketUrl.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ticketUrl))
                    context.startActivity(intent)
                }
            },
            gradient = VibeGradients.PinkYellow,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Default.ShoppingCart
        )
    }
}

@Composable
private fun FloatingActions(
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Back button
        FloatingActionButton(
            onClick = onBackClick,
            containerColor = Color.Black.copy(alpha = 0.5f),
            contentColor = Color.White,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(VibesSpacing.sm)) {
            // Share button
            FloatingActionButton(
                onClick = onShareClick,
                containerColor = Color.Black.copy(alpha = 0.5f),
                contentColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share")
            }

            // Save button
            FloatingActionButton(
                onClick = onSaveClick,
                containerColor = if (isSaved) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Black.copy(alpha = 0.5f)
                },
                contentColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isSaved) "Saved" else "Save"
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(VibesSpacing.md))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(VibesSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "😕", style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(VibesSpacing.sm))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(VibesSpacing.md))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

// Helper function
private fun formatDate(date: String, time: String): String {
    if (date.isEmpty()) return "Date TBA"

    val parts = date.split("-")
    if (parts.size != 3) return date

    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val day = parts[2]
    val month = months.getOrNull(parts[1].toIntOrNull()?.minus(1) ?: 0) ?: parts[1]
    val year = parts[0]

    val timeStr = if (time.isNotEmpty()) " at $time" else ""

    return "$month $day, $year$timeStr"
}

private fun shareConcert(context: Context, concertName: String, ticketUrl: String) {
    val shareText = "Check out $concertName on Vibes! $ticketUrl"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Concert"))
}
