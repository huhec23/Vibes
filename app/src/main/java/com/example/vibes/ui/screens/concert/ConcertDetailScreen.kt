package com.example.vibes.ui.screens.concert

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.vibes.ui.components.InfoSection
import com.example.vibes.ui.components.VenueMap
import com.example.vibes.utils.formatPriceRange
import com.example.vibes.viewmodel.ConcertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConcertDetailScreen(
    concertId: String,
    onNavigateBack: () -> Unit,
    onNavigateToPeopleList: (String) -> Unit,
    concertViewModel: ConcertViewModel = viewModel()
) {
    val uiState by concertViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Cargar detalles del concierto solo si no está ya cargado
    LaunchedEffect(concertId) {
        if (uiState.selectedConcert == null || uiState.selectedConcert?.id != concertId) {
            concertViewModel.loadConcertById(concertId)
        }
    }

    val concert = uiState.selectedConcert
    val isUserAttending = concert?.let { concertViewModel.isUserAttending(it.id) } ?: false

    Scaffold(
        topBar = {
            com.example.vibes.ui.components.VibesTopBar(
                title = concert?.name ?: "Concert Details",
                showBackButton = true,
                onBackClick = onNavigateBack
            ) {
                com.example.vibes.ui.components.VibesTopBarAction(
                    icon = Icons.Default.Share,
                    onClick = {
                        concert?.let { shareConcert(context, it.name, it.ticketUrl) }
                    },
                    contentDescription = "Share"
                )
                com.example.vibes.ui.components.VibesTopBarAction(
                    icon = if (isUserAttending) Icons.Default.Check else Icons.Default.Add,
                    onClick = {
                        if (isUserAttending) {
                            concertViewModel.cancelAttendance(concert!!.id)
                        } else {
                            concertViewModel.markAttendance(concert!!.id)
                        }
                    },
                    contentDescription = if (isUserAttending) "Cancel" else "Mark as Going",
                    gradient = isUserAttending
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && concert == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.errorMessage != null && concert == null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "😕",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessage ?: "Unknown error",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { concertViewModel.loadConcertById(concertId) }) {
                            Text("Retry")
                        }
                    }
                }

                concert != null -> {
                    ConcertDetailContent(
                        concert = concert,
                        isUserAttending = isUserAttending,
                        attendeesCount = uiState.attendeesCount,
                        attendeeIds = uiState.attendeeIds,
                        onNavigateToPeopleList = onNavigateToPeopleList,
                        context = context,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun ConcertDetailContent(
    concert: com.example.vibes.data.model.Concert,
    isUserAttending: Boolean,
    attendeesCount: Int,
    attendeeIds: List<String>,
    onNavigateToPeopleList: (String) -> Unit,
    context: Context,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Hero Image
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                AsyncImage(
                    model = concert.imageUrl,
                    contentDescription = concert.name,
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
                                    Color.Black.copy(alpha = 0.7f)
                                ),
                                startY = 100f
                            )
                        )
                )

                // Badge "Going"
                if (isUserAttending) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Going",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Main Info Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = concert.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = concert.artistName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    if (concert.genre.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = concert.genre,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Date & Time Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    InfoSection(
                        icon = Icons.Default.CalendarToday,
                        title = "Fecha y Hora"
                    ) {
                        Text(
                            text = formatDate(concert.date, concert.time),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Venue Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    InfoSection(
                        icon = Icons.Default.LocationOn,
                        title = "Ubicación"
                    ) {
                        Text(
                            text = concert.venueName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = concert.venueAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = concert.city,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (concert.latitude != 0.0 && concert.longitude != 0.0) {
                            Spacer(modifier = Modifier.height(16.dp))
                            VenueMap(
                                latitude = concert.latitude,
                                longitude = concert.longitude,
                                venueName = concert.venueName
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(
                                onClick = {
                                    openInGoogleMaps(
                                        context,
                                        concert.latitude,
                                        concert.longitude,
                                        concert.venueName
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Abrir en Google Maps")
                            }
                        }
                    }
                }
            }
        }

        // Price Section
        if (concert.priceMin != null || concert.priceMax != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        InfoSection(
                            icon = Icons.Default.AttachMoney,
                            title = "Precio"
                        ) {
                            Text(
                                text = formatPriceRange(
                                    concert.priceMin,
                                    concert.priceMax,
                                    concert.currency
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (concert.ticketUrl.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(concert.ticketUrl))
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Comprar Tickets")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attendees Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    InfoSection(
                        icon = Icons.Default.People,
                        title = "Asistentes"
                    ) {
                        val attendeesText = when (attendeesCount) {
                            0 -> "Sé el primero en ir a este evento"
                            1 -> "1 persona va a este evento"
                            else -> "$attendeesCount personas van a este evento"
                        }

                        Text(
                            text = attendeesText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (attendeeIds.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))

                            // Preview de asistentes (primeros 5)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy((-8).dp)
                            ) {
                                items(attendeeIds.take(5)) { userId ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { onNavigateToPeopleList(concert.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Ver todos los asistentes")
                                Spacer(modifier = Modifier.width(4.dp))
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
        }
    }
}

// Helper para formatear fecha
private fun formatDate(date: String, time: String): String {
    if (date.isEmpty()) return "Fecha por confirmar"

    val parts = date.split("-")
    if (parts.size != 3) return date

    val months = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )

    val day = parts[2]
    val month = months.getOrNull(parts[1].toIntOrNull()?.minus(1) ?: 0) ?: parts[1]
    val year = parts[0]

    val timeStr = if (time.isNotEmpty()) " • $time" else ""

    return "$day de $month de $year$timeStr"
}

// Helper para abrir Google Maps
private fun openInGoogleMaps(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String
) {
    val uri = "geo:$latitude,$longitude?q=$latitude,$longitude($label)"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    intent.setPackage("com.google.android.apps.maps")

    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        // Fallback: abrir en navegador
        val browserUri = "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(browserUri)))
    }
}

// Helper para compartir concierto
private fun shareConcert(context: Context, concertName: String, ticketUrl: String) {
    val shareText = "¡Mira este concierto! $concertName\n$ticketUrl"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir concierto"))
}
