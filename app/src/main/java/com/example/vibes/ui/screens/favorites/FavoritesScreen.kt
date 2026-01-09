package com.example.vibes.ui.screens.favorites

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vibes.data.model.Concert
import com.example.vibes.ui.components.ConcertCard
import com.example.vibes.ui.components.VibesTopBar
import com.example.vibes.ui.components.VibesTopBarAction
import com.example.vibes.viewmodel.ConcertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToConcertDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    concertViewModel: ConcertViewModel = viewModel()
) {
    val uiState by concertViewModel.uiState.collectAsState()

    // Filtrar solo los conciertos a los que el usuario va
    val favoriteConcerts = remember(uiState.concerts, uiState.userConcerts) {
        uiState.concerts.filter { concert ->
            uiState.userConcerts.contains(concert.id)
        }
    }

    val isLoading = uiState.isLoading

    Scaffold(
        topBar = {
            VibesTopBar(
                title = "Favorites",
                subtitle = "${favoriteConcerts.size} concerts",
                showBackButton = true,
                onBackClick = onNavigateBack
            ) {
                VibesTopBarAction(
                    icon = Icons.Default.Sort,
                    onClick = { /* TODO: Implementar ordenamiento */ },
                    contentDescription = "Sort"
                )
                VibesTopBarAction(
                    icon = Icons.Default.FilterList,
                    onClick = { /* TODO: Implementar filtros */ },
                    contentDescription = "Filter"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                favoriteConcerts.isEmpty() -> {
                    EmptyFavoritesState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = favoriteConcerts,
                            key = { it.id }
                        ) { concert ->
                            ConcertCard(
                                concert = concert,
                                isGoing = true,
                                onCardClick = {
                                    concertViewModel.selectConcert(concert)
                                    onNavigateToConcertDetail(concert.id)
                                },
                                onGoingClick = {
                                    concertViewModel.cancelAttendance(concert.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Animated heart icon
        val infiniteTransition = rememberInfiniteTransition(label = "heart")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "heartScale"
        )

        Text(
            text = "❤️",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No Favorites Yet",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Start exploring and save concerts you're interested in",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { /* TODO: Navegar a explorar */ }
        ) {
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Explore Concerts")
        }
    }
}
