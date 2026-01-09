package com.example.vibes.ui.screens.explore

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vibes.ui.components.*
import com.example.vibes.ui.theme.VibeGradients
import com.example.vibes.viewmodel.ConcertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onNavigateToConcertDetail: (String) -> Unit = {},
    concertViewModel: ConcertViewModel = viewModel()
) {
    val uiState by concertViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(ViewMode.LIST) }

    // Pull to refresh state
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            pullToRefreshState.endRefresh()
        }
    }

    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            // Refresh will be handled by ending the refresh state
            kotlinx.coroutines.delay(1000)
            pullToRefreshState.endRefresh()
        }
    }

    // Filtrar conciertos según búsqueda y categoría
    val filteredConcerts = remember(searchQuery, selectedCategory, uiState.concerts) {
        uiState.concerts.filter { concert ->
            val matchesSearch = searchQuery.isEmpty() ||
                concert.name.contains(searchQuery, ignoreCase = true) ||
                concert.artistName.contains(searchQuery, ignoreCase = true) ||
                concert.venueName.contains(searchQuery, ignoreCase = true) ||
                concert.city.contains(searchQuery, ignoreCase = true)

            val matchesCategory = selectedCategory == null ||
                selectedCategory?.id == "all" ||
                concert.genre.contains(selectedCategory?.name ?: "", ignoreCase = true)

            matchesSearch && matchesCategory
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(pullToRefreshState.nestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
        // Header con gradiente
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(VibeGradients.PurplePink)
                )
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Discover concerts near you",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    // Toggle view mode
                    Surface(
                        onClick = {
                            viewMode = if (viewMode == ViewMode.LIST) ViewMode.MAP else ViewMode.LIST
                        },
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (viewMode == ViewMode.LIST) Icons.Default.Map else Icons.Default.List,
                            contentDescription = "Toggle view",
                            tint = Color.White,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Barra de búsqueda
                VibesSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search concerts, artists, venues...",
                    suggestions = emptyList()
                )
            }
        }

        // Bottom Sheet de filtros
        if (showFilters) {
            FilterBottomSheet(
                onDismiss = { showFilters = false },
                onApplyFilters = { filters ->
                    // TODO: Aplicar filtros
                }
            )
        }

        // Categorías
        CategoryRow(
            categories = defaultCategories,
            selectedCategory = selectedCategory,
            onCategorySelected = { category ->
                selectedCategory = if (selectedCategory == category) null else category
            },
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Barra de resultados y filtros
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${filteredConcerts.size} concerts found",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (selectedCategory != null && selectedCategory?.id != "all") {
                    Text(
                        text = "in ${selectedCategory?.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Botón de ordenar
                Surface(
                    onClick = { /* TODO: Implementar ordenamiento */ },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sort",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Botón de filtros
                Surface(
                    onClick = { showFilters = true },
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Filter",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Contenido
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = {
                fadeIn() + slideInVertically() togetherWith fadeOut() + slideOutVertically()
            },
            label = "viewMode"
        ) { mode ->
            when (mode) {
                ViewMode.LIST -> {
                    if (filteredConcerts.isEmpty()) {
                        EmptyExploreState(
                            searchQuery = searchQuery,
                            hasCategory = selectedCategory != null && selectedCategory?.id != "all",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(
                                items = filteredConcerts,
                                key = { it.id }
                            ) { concert ->
                                ConcertCard(
                                    concert = concert,
                                    isGoing = uiState.userConcerts.contains(concert.id),
                                    onCardClick = {
                                        concertViewModel.selectConcert(concert)
                                        onNavigateToConcertDetail(concert.id)
                                    },
                                    onGoingClick = {
                                        if (uiState.userConcerts.contains(concert.id)) {
                                            concertViewModel.cancelAttendance(concert.id)
                                        } else {
                                            concertViewModel.markAttendance(concert.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                ViewMode.MAP -> {
                    MapView(
                        concerts = filteredConcerts,
                        onConcertClick = { concert ->
                            concertViewModel.selectConcert(concert)
                            onNavigateToConcertDetail(concert.id)
                        }
                    )
                }
            }
        }
        }

        // Pull to refresh indicator
        PullToRefreshContainer(
            state = pullToRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun EmptyExploreState(
    searchQuery: String,
    hasCategory: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🔍",
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No concerts found",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when {
                searchQuery.isNotEmpty() -> "Try different search terms"
                hasCategory -> "Try selecting a different category"
                else -> "Check back later for new concerts"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MapView(
    concerts: List<com.example.vibes.data.model.Concert>,
    onConcertClick: (com.example.vibes.data.model.Concert) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "🗺️",
                style = MaterialTheme.typography.displayLarge
            )
            Text(
                text = "Map View",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Coming soon!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${concerts.size} concerts on map",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

enum class ViewMode {
    LIST, MAP
}
