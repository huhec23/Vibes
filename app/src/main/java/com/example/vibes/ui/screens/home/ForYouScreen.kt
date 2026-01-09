package com.example.vibes.ui.screens.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vibes.ui.components.*
import com.example.vibes.ui.theme.VibesSpacing
import com.example.vibes.viewmodel.HomeViewModel
import java.time.LocalTime

/**
 * Pantalla Principal "Para Ti" - Feed personalizado
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForYouScreen(
    onNavigateToConcertDetail: (String) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel(),
    concertViewModel: com.example.vibes.viewmodel.ConcertViewModel = viewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Estados para búsqueda y filtros
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var showFilters by remember { mutableStateOf(false) }

    // Búsquedas recientes
    val recentSearches = remember { listOf("Kendrick Lamar", "Conciertos Pop", "Madrid") }

    // Inicializar con contexto
    LaunchedEffect(Unit) {
        homeViewModel.initialize(context)
    }

    // Launcher para pedir permisos
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            homeViewModel.onLocationPermissionGranted()
        }
    }

    // Pull to refresh state
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            pullToRefreshState.endRefresh()
        }
    }

    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            homeViewModel.refresh()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(pullToRefreshState.nestedScrollConnection)
    ) {
        // Filter Bottom Sheet
        if (showFilters) {
            FilterBottomSheet(
                onDismiss = { showFilters = false },
                onApplyFilters = { filters ->
                    // TODO: Aplicar filtros al ViewModel
                }
            )
        }

        // Contenido
        if (!uiState.hasLocationPermission) {
            // Solicitud de permisos
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Permiso de Ubicación",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Permite a Vibes acceder a tu ubicación para encontrar conciertos cerca de ti",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                ) {
                    Text("Permitir Acceso")
                }
            }
        } else {
            when {
                uiState.isLoading && uiState.concerts.isEmpty() -> {
                    // Estado de carga
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = VibesSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(VibesSpacing.md)
                    ) {
                        items(3) {
                            ConcertCardLoading(
                                modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)
                            )
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    // Estado de error
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "😕", style = MaterialTheme.typography.displayLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessage ?: "Error desconocido",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { homeViewModel.refresh() }) {
                            Text("Reintentar")
                        }
                    }
                }

                uiState.concerts.isEmpty() -> {
                    // Estado vacío
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎵", style = MaterialTheme.typography.displayLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No se encontraron conciertos cerca",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Intenta refrescar o vuelve más tarde",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    // Contenido principal
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(VibesSpacing.lg)
                    ) {
                        // Cabecera de saludo
                        item {
                            GreetingHeader(
                                userName = "Alex", // TODO: Obtener del perfil
                                onNotificationClick = { /* TODO */ },
                                modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal, vertical = VibesSpacing.md)
                            )
                        }

                        // Barra de búsqueda
                        item {
                            VibesSearchBar(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal),
                                placeholder = "Buscar conciertos, artistas, lugares...",
                                recentSearches = recentSearches,
                                onRecentSearchClick = { searchQuery = it },
                                onClearRecentSearch = { /* TODO: Eliminar de recientes */ },
                                onVoiceSearchClick = { /* TODO: Búsqueda por voz */ }
                            )
                        }

                        // Acciones rápidas
                        item {
                            QuickActionRow(
                                actions = defaultQuickActions,
                                onActionClick = { action ->
                                    // TODO: Manejar acción rápida
                                }
                            )
                        }

                        // Sección destacada (horizontal)
                        if (uiState.concerts.isNotEmpty()) {
                            item {
                                Column {
                                    SectionHeader(
                                        title = "No te lo pierdas",
                                        onSeeAllClick = { /* TODO */ }
                                    )
                                    Spacer(modifier = Modifier.height(VibesSpacing.md))
                                    FeaturedConcertCarousel(
                                        concerts = uiState.concerts.take(5),
                                        onConcertClick = { concert ->
                                            concertViewModel.selectConcert(concert)
                                            onNavigateToConcertDetail(concert.id)
                                        }
                                    )
                                }
                            }
                        }

                        // Integración Spotify (placeholder)
                        item {
                            Column(modifier = Modifier.padding(horizontal = VibesSpacing.screenHorizontal)) {
                                SpotifyArtistMatchCard(
                                    totalArtists = 12,
                                    totalConcerts = 8,
                                    topArtists = listOf(
                                        SpotifyArtist("1", "Kendrick Lamar", "Hip Hop", ""),
                                        SpotifyArtist("2", "Drake", "Hip Hop", ""),
                                        SpotifyArtist("3", "SZA", "R&B", "")
                                    ),
                                    onSeeAllClick = { /* TODO */ }
                                )
                            }
                        }

                        // Categorías
                        item {
                            CategoryRow(
                                categories = defaultCategories,
                                selectedCategory = selectedCategory,
                                onCategorySelected = { category ->
                                    selectedCategory = if (selectedCategory == category) null else category
                                }
                            )
                        }

                        // Título de sección para conciertos horizontales
                        item {
                            SectionHeader(
                                title = if (selectedCategory != null) {
                                    "Conciertos de ${selectedCategory?.name}"
                                } else {
                                    "Cerca de ti"
                                },
                                modifier = Modifier.padding(top = VibesSpacing.md)
                            )
                        }

                        // Conciertos en HORIZONTAL (LazyRow)
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(VibesSpacing.md),
                                contentPadding = PaddingValues(horizontal = VibesSpacing.screenHorizontal)
                            ) {
                                items(uiState.concerts) { concert ->
                                    ConcertCard(
                                        concert = concert,
                                        isGoing = uiState.userConcerts.contains(concert.id),
                                        friendsGoing = 0,
                                        totalGoing = 0,
                                        distance = null,
                                        price = null,
                                        onCardClick = {
                                            concertViewModel.selectConcert(concert)
                                            onNavigateToConcertDetail(concert.id)
                                        },
                                        onGoingClick = {
                                            homeViewModel.toggleAttendance(concert)
                                        },
                                        onShareClick = {
                                            // TODO: Compartir concierto
                                        },
                                        modifier = Modifier.width(320.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Indicador de pull to refresh
        PullToRefreshContainer(
            state = pullToRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun GreetingHeader(
    userName: String,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        val hour = LocalTime.now().hour
        when (hour) {
            in 0..11 -> "Buenos días"
            in 12..19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "$greeting, $userName 👋",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Encuentra tu próximo concierto",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(onClick = onNotificationClick) {
            BadgedBox(
                badge = {
                    Badge {
                        Text("3") // TODO: Contador real de notificaciones
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notificaciones",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
