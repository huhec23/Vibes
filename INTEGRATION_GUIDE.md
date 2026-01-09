# 🔧 Guía de Integración - VibesApp Design System

Esta guía te ayudará a integrar las nuevas mejoras de diseño en tu aplicación existente.

---

## 📋 Checklist de Integración

### 1. ✅ Archivos Existentes que NO Necesitan Cambios

Estos archivos ya están optimizados y funcionan perfecto:
- ✅ `ui/theme/Color.kt` (mejorado)
- ✅ `ui/theme/Theme.kt`
- ✅ `ui/theme/Type.kt`
- ✅ `ui/theme/GradientDefaults.kt`
- ✅ `ui/components/GlassmorphicCard.kt`
- ✅ `ui/components/GradientButton.kt`
- ✅ `ui/components/AnimatedBadge.kt`
- ✅ `ui/components/PillTag.kt`

### 2. 🔄 Archivos que Necesitan Actualización

#### A. `NavGraph.kt` - Añadir Nuevas Rutas

```kotlin
// Añadir imports
import com.example.vibes.ui.screens.home.ForYouScreen
import com.example.vibes.ui.screens.concert.EnhancedConcertDetailScreen

// En tu NavHost, reemplazar HomeScreen con ForYouScreen:
composable(Routes.HOME) {
    ForYouScreen(
        onNavigateToConcertDetail = { concertId ->
            navController.navigate("${Routes.CONCERT_DETAIL}/$concertId")
        },
        onNavigateToProfile = {
            navController.navigate(Routes.PROFILE)
        }
    )
}

// Opcional: Añadir ruta para la versión mejorada de Concert Detail
composable(
    route = "${Routes.CONCERT_DETAIL_ENHANCED}/{concertId}",
    arguments = listOf(navArgument("concertId") { type = NavType.StringType })
) { backStackEntry ->
    val concertId = backStackEntry.arguments?.getString("concertId") ?: ""
    EnhancedConcertDetailScreen(
        concertId = concertId,
        onNavigateBack = { navController.popBackStack() }
    )
}
```

#### B. `MainActivity.kt` - Sin Cambios Necesarios

Tu MainActivity ya está perfecta, no necesita cambios.

#### C. `HomeViewModel.kt` - Opcional: Añadir Nuevos Estados

```kotlin
// Opcional: Añadir estados para features premium
data class HomeUiState(
    // Estados existentes...
    val concerts: List<Concert> = emptyList(),
    val isLoading: Boolean = false,

    // NUEVOS: Para features premium
    val spotifyArtists: List<SpotifyArtist> = emptyList(),
    val friendsActivity: List<FriendActivity> = emptyList(),
    val recentSearches: List<String> = emptyList()
)
```

---

## 🎯 Migración Paso a Paso

### Paso 1: Probar ForYouScreen

1. Actualiza `NavGraph.kt` con la nueva ruta
2. Ejecuta la app
3. La nueva home debería funcionar con tus datos existentes
4. Los placeholders de Spotify y Friends se mostrarán con datos de ejemplo

### Paso 2: Actualizar ConcertCard en HomeScreen Original (Opcional)

Si prefieres mantener el HomeScreen original pero quieres las mejoras del ConcertCard:

```kotlin
// En HomeScreen.kt
items(uiState.concerts) { concert ->
    ConcertCard(
        concert = concert,
        isGoing = uiState.userConcerts.contains(concert.id),
        // NUEVOS parámetros opcionales
        friendsGoing = 0, // TODO: Conectar con backend
        totalGoing = 0,   // TODO: Conectar con backend
        distance = null,  // TODO: Calcular desde ubicación
        price = null,     // TODO: Obtener de Ticketmaster
        onCardClick = { onNavigateToConcertDetail(concert.id) },
        onGoingClick = { homeViewModel.toggleAttendance(concert) },
        onShareClick = { /* TODO: Share */ },
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
```

### Paso 3: Probar EnhancedConcertDetailScreen

1. Añade la ruta en `NavGraph.kt`
2. Actualiza el click handler en ConcertCard para usar la nueva ruta:

```kotlin
onCardClick = {
    navController.navigate("concert_detail_enhanced/${concert.id}")
}
```

---

## 💾 Integración con Backend

### 1. Spotify Integration

```kotlin
// En tu ViewModel o Repository
class SpotifyRepository {
    suspend fun getUserTopArtists(): List<SpotifyArtist> {
        // 1. Autenticar con Spotify
        // 2. Obtener top 50 artists
        // 3. Transformar a SpotifyArtist data class
        // 4. Match con conciertos de Ticketmaster
        return spotifyArtists
    }
}

// Uso en ForYouScreen
val spotifyArtists by viewModel.spotifyArtists.collectAsState()

SpotifyArtistMatchCard(
    totalArtists = spotifyArtists.size,
    totalConcerts = spotifyArtists.sumOf { it.concertsCount },
    topArtists = spotifyArtists.take(5),
    onSeeAllClick = { /* Navigate to all artists */ }
)
```

### 2. Friends System

```kotlin
// Data model
data class Friendship(
    val friendId: String,
    val friendName: String,
    val friendAvatar: String,
    val status: FriendshipStatus
)

// En tu ViewModel
class SocialViewModel : ViewModel() {
    private val _friendsActivity = MutableStateFlow<List<FriendActivity>>(emptyList())
    val friendsActivity = _friendsActivity.asStateFlow()

    fun loadFriendsActivity() {
        viewModelScope.launch {
            val activities = socialRepository.getFriendsActivity()
            _friendsActivity.value = activities
        }
    }
}

// Uso en UI
val friendsActivity by socialViewModel.friendsActivity.collectAsState()

friendsActivity.forEach { activity ->
    FriendActivityCard(
        activity = activity,
        onUserClick = { /* Navigate to profile */ },
        onConcertClick = { /* Navigate to concert */ }
    )
}
```

### 3. Search System

```kotlin
class SearchViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    private val _suggestions = MutableStateFlow<List<SearchSuggestion>>(emptyList())

    init {
        // Cargar recent searches desde SharedPreferences o Room
        loadRecentSearches()

        // Auto-complete mientras el usuario escribe
        _searchQuery
            .debounce(300)
            .onEach { query ->
                if (query.isNotEmpty()) {
                    _suggestions.value = searchRepository.getSuggestions(query)
                }
            }
            .launchIn(viewModelScope)
    }

    fun addRecentSearch(query: String) {
        val updated = listOf(query) + _recentSearches.value
        _recentSearches.value = updated.take(10).distinct()
        saveRecentSearches(updated)
    }
}
```

### 4. Notifications System

```kotlin
// Tipos de notificaciones
sealed class VibesNotification {
    data class ArtistAnnouncement(
        val artistName: String,
        val tourName: String,
        val concertCount: Int
    ) : VibesNotification()

    data class FriendGoing(
        val friendName: String,
        val concertName: String
    ) : VibesNotification()

    data class PriceDrop(
        val concertName: String,
        val oldPrice: Double,
        val newPrice: Double
    ) : VibesNotification()

    data class ConcertReminder(
        val concertName: String,
        val hoursUntil: Int
    ) : VibesNotification()
}

// Firebase Cloud Messaging Handler
class VibesFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val notification = parseNotification(message.data)
        showNotification(notification)
    }
}
```

---

## 🎨 Personalización de Componentes

### Customizar Quick Actions

```kotlin
// En ForYouScreen o un ViewModel
val customQuickActions = listOf(
    QuickAction(
        id = "near_me",
        label = "Near Me",
        icon = Icons.Default.LocationOn,
        gradient = VibeGradients.CyanPurple
    ),
    QuickAction(
        id = "free_events",
        label = "Free Events",
        icon = Icons.Default.Money,
        gradient = VibeGradients.LimeCyan
    ),
    QuickAction(
        id = "this_weekend",
        label = "This Weekend",
        icon = Icons.Default.Weekend,
        gradient = VibeGradients.Sunset
    )
)

QuickActionRow(
    actions = customQuickActions,
    onActionClick = { action ->
        when (action.id) {
            "near_me" -> viewModel.filterByLocation()
            "free_events" -> viewModel.filterByPrice(0.0)
            "this_weekend" -> viewModel.filterByDateRange(thisWeekend)
        }
    }
)
```

### Customizar Categories

```kotlin
val customCategories = listOf(
    Category(
        id = "reggaeton",
        name = "Reggaeton",
        icon = Icons.Default.MusicNote,
        gradient = VibeGradients.OrangePink
    ),
    Category(
        id = "indie",
        name = "Indie",
        icon = Icons.Default.Album,
        gradient = VibeGradients.CyanPurple
    )
)
```

---

## 🔍 Debugging y Testing

### 1. Test Loading States

```kotlin
// Forzar loading state para ver shimmer
@Preview
@Composable
fun PreviewLoadingState() {
    VibesTheme {
        Column {
            repeat(3) {
                ConcertCardLoading()
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
```

### 2. Test Empty States

```kotlin
@Preview
@Composable
fun PreviewEmptyState() {
    VibesTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎵", style = MaterialTheme.typography.displayLarge)
                Text("No concerts found")
            }
        }
    }
}
```

### 3. Test Error States

```kotlin
@Preview
@Composable
fun PreviewErrorState() {
    VibesTheme {
        ErrorState(
            message = "Failed to load concerts",
            onRetry = { }
        )
    }
}
```

---

## 📱 Responsive Design

### Adaptar para Tablets

```kotlin
@Composable
fun ResponsiveConcertCard(concert: Concert) {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    if (isTablet) {
        // Versión tablet: 2 columns grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ConcertCard(
                concert = concert,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        // Versión móvil: Full width
        ConcertCard(concert = concert)
    }
}
```

---

## 🚀 Performance Optimization

### 1. Lazy Loading de Imágenes

```kotlin
// Ya implementado en ConcertCard con Coil
AsyncImage(
    model = concert.imageUrl,
    contentDescription = concert.name,
    placeholder = painterResource(R.drawable.placeholder),
    error = painterResource(R.drawable.error),
    contentScale = ContentScale.Crop
)
```

### 2. Paginación de Listas

```kotlin
class ConcertViewModel : ViewModel() {
    private var currentPage = 0
    private val pageSize = 20

    fun loadMoreConcerts() {
        viewModelScope.launch {
            val newConcerts = repository.getConcerts(
                page = currentPage,
                size = pageSize
            )
            _concerts.value += newConcerts
            currentPage++
        }
    }
}

// En LazyColumn
items(concerts) { concert ->
    ConcertCard(concert)

    // Load more when reaching end
    if (concerts.last() == concert) {
        LaunchedEffect(Unit) {
            viewModel.loadMoreConcerts()
        }
    }
}
```

### 3. Remember con Keys

```kotlin
// Evitar recomposiciones innecesarias
val shimmerBrush = remember(concert.id) {
    rememberShimmerEffect()
}
```

---

## 🎯 Migration Checklist Final

- [ ] Añadir nuevas rutas en NavGraph
- [ ] Probar ForYouScreen
- [ ] Probar EnhancedConcertDetailScreen
- [ ] Integrar Spotify API (si aplica)
- [ ] Implementar sistema de amigos
- [ ] Configurar push notifications
- [ ] Añadir search autocomplete
- [ ] Implementar recent searches
- [ ] Conectar datos reales de distance
- [ ] Conectar datos reales de price
- [ ] Conectar datos reales de attendees
- [ ] Testing en diferentes dispositivos
- [ ] Testing de dark mode
- [ ] Testing de accesibilidad

---

## 🐛 Troubleshooting

### Problema: "Unresolved reference: VibesSpacing"

**Solución:**
```kotlin
// Asegúrate de importar
import com.example.vibes.ui.theme.VibesSpacing
```

### Problema: "Shimmer no se ve"

**Solución:**
```kotlin
// Verifica que estés usando el modifier correcto
Box(
    modifier = Modifier
        .fillMaxWidth()
        .height(200.dp)
        .background(rememberShimmerEffect()) // ✅ Correcto
)
```

### Problema: "Gradientes no funcionan en botones"

**Solución:**
```kotlin
// Usa GradientButton en lugar de Button estándar
GradientButton(
    text = "Going",
    onClick = { },
    gradient = VibeGradients.PurplePink // ✅
)
```

---

## 📚 Recursos Adicionales

### Documentación Recomendada
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)
- [Spotify Web API](https://developer.spotify.com/documentation/web-api)
- [Ticketmaster Discovery API](https://developer.ticketmaster.com/products-and-docs/apis/discovery-api/v2/)

### Ejemplos de Código
Todos los componentes nuevos tienen ejemplos de uso en sus respectivos archivos.

### Support
Si encuentras algún problema, revisa:
1. DESIGN_SYSTEM_GUIDE.md para la documentación completa
2. Los comentarios en el código fuente
3. Los previews de Compose

---

## 🎉 ¡Listo para Lanzar!

Tu app ahora tiene:
- ✅ Diseño moderno y profesional
- ✅ Componentes reutilizables
- ✅ Sistema escalable
- ✅ Preparado para features premium
- ✅ Código limpio y documentado

**¡A dar caña! 🚀**

---

*Guía de Integración - VibesApp v2.0*
*Última actualización: 8 de Enero 2026*
