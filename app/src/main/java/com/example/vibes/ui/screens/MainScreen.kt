package com.example.vibes.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.vibes.ui.components.AnimatedBottomBar
import com.example.vibes.ui.components.BottomNavItem
import com.example.vibes.ui.components.scaleWithFade
import com.example.vibes.ui.screens.explore.ExploreScreen
import com.example.vibes.ui.screens.favorites.FavoritesScreen
import com.example.vibes.ui.screens.home.ForYouScreen
import com.example.vibes.ui.screens.profile.ProfileScreen

// Sin redondeado en scaffold

sealed class MainDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : MainDestination("main_home", "Home", Icons.Default.Home)
    object Explore : MainDestination("main_explore", "Explore", Icons.Default.Explore)
    object Favorites : MainDestination("main_favorites", "Favorites", Icons.Default.Favorite)
    object Profile : MainDestination("main_profile", "Profile", Icons.Default.Person)
}

@Composable
fun MainScreen(
    onNavigateToConcertDetail: (String) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainDestination.Home.route) }

    val bottomNavItems = listOf(
        BottomNavItem(
            icon = Icons.Default.Home,
            label = "Home",
            route = MainDestination.Home.route
        ),
        BottomNavItem(
            icon = Icons.Default.Explore,
            label = "Explore",
            route = MainDestination.Explore.route
        ),
        BottomNavItem(
            icon = Icons.Default.Favorite,
            label = "Favorites",
            route = MainDestination.Favorites.route
        ),
        BottomNavItem(
            icon = Icons.Default.Person,
            label = "Profile",
            route = MainDestination.Profile.route
        )
    )

    Scaffold(
        bottomBar = {
            AnimatedBottomBar(
                items = bottomNavItems,
                currentRoute = selectedTab,
                onItemClick = { route -> selectedTab = route }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { scaleWithFade() },
                label = "mainScreenTransition"
            ) { currentTab ->
                when (currentTab) {
                    MainDestination.Home.route -> {
                        ForYouScreen(
                            onNavigateToConcertDetail = onNavigateToConcertDetail,
                            onNavigateToProfile = { selectedTab = MainDestination.Profile.route }
                        )
                    }
                    MainDestination.Explore.route -> {
                        ExploreScreen(
                            onNavigateToConcertDetail = onNavigateToConcertDetail
                        )
                    }
                    MainDestination.Favorites.route -> {
                        FavoritesScreen(
                            onNavigateBack = { selectedTab = MainDestination.Home.route },
                            onNavigateToConcertDetail = onNavigateToConcertDetail
                        )
                    }
                    MainDestination.Profile.route -> {
                        ProfileScreen(
                            onLogout = onLogout,
                            onNavigateBack = { selectedTab = MainDestination.Home.route }
                        )
                    }
                }
            }
        }
    }
}
