package com.example.vibes.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.theme.VibeGradients

@Composable
fun CategoryRow(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(categories) { category ->
            CategoryChip(
                category = category,
                isSelected = selectedCategory == category,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "categoryScale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .height(100.dp)
            .width(120.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isSelected) {
                        Modifier.background(
                            brush = Brush.linearGradient(category.gradient)
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.name,
                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    onDismiss: () -> Unit,
    onApplyFilters: (FilterState) -> Unit,
    currentFilters: FilterState = FilterState(),
    modifier: Modifier = Modifier
) {
    var tempFilters by remember { mutableStateOf(currentFilters) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                TextButton(onClick = { tempFilters = FilterState() }) {
                    Text("Reset")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Date Range
            FilterSection(title = "Date Range") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Today", "This Week", "This Month", "Custom").forEach { range ->
                        FilterChip(
                            label = range,
                            selected = tempFilters.dateRange == range,
                            onClick = { tempFilters = tempFilters.copy(dateRange = range) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Price Range
            FilterSection(title = "Price Range") {
                Column {
                    Text(
                        text = "€${tempFilters.priceMin.toInt()} - €${tempFilters.priceMax.toInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RangeSlider(
                        value = tempFilters.priceMin..tempFilters.priceMax,
                        onValueChange = { range ->
                            tempFilters = tempFilters.copy(
                                priceMin = range.start,
                                priceMax = range.endInclusive
                            )
                        },
                        valueRange = 0f..200f,
                        steps = 19
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Genres
            FilterSection(title = "Genres") {
                val genres = listOf("Rock", "Pop", "Hip Hop", "Electronic", "Jazz", "Classical", "Country", "R&B")
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    genres.forEach { genre ->
                        FilterChip(
                            label = genre,
                            selected = tempFilters.genres.contains(genre),
                            onClick = {
                                tempFilters = if (tempFilters.genres.contains(genre)) {
                                    tempFilters.copy(genres = tempFilters.genres - genre)
                                } else {
                                    tempFilters.copy(genres = tempFilters.genres + genre)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Distance
            FilterSection(title = "Distance") {
                Column {
                    Text(
                        text = "${tempFilters.distance.toInt()} km",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = tempFilters.distance,
                        onValueChange = { tempFilters = tempFilters.copy(distance = it) },
                        valueRange = 5f..100f,
                        steps = 18
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Apply button
            GradientButton(
                text = "Apply Filters",
                onClick = {
                    onApplyFilters(tempFilters)
                    onDismiss()
                },
                gradient = VibeGradients.PurplePink,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

// Data classes
data class Category(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

data class FilterState(
    val dateRange: String = "This Week",
    val priceMin: Float = 0f,
    val priceMax: Float = 100f,
    val distance: Float = 25f,
    val genres: Set<String> = emptySet()
)

// Predefined categories
val defaultCategories = listOf(
    Category(
        id = "all",
        name = "All",
        icon = Icons.Default.MusicNote,
        gradient = VibeGradients.PurplePink
    ),
    Category(
        id = "rock",
        name = "Rock",
        icon = Icons.Default.GraphicEq,
        gradient = VibeGradients.OrangePink
    ),
    Category(
        id = "pop",
        name = "Pop",
        icon = Icons.Default.Star,
        gradient = VibeGradients.PinkYellow
    ),
    Category(
        id = "electronic",
        name = "Electronic",
        icon = Icons.Default.Widgets,
        gradient = VibeGradients.CyanPurple
    ),
    Category(
        id = "jazz",
        name = "Jazz",
        icon = Icons.Default.Piano,
        gradient = VibeGradients.Sunset
    ),
    Category(
        id = "hiphop",
        name = "Hip Hop",
        icon = Icons.Default.Album,
        gradient = VibeGradients.LimeCyan
    )
)
