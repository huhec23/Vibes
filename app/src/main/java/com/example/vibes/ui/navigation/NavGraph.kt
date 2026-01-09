package com.example.vibes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.vibes.ui.screens.auth.LoginScreen
import com.example.vibes.ui.screens.auth.SignUpScreen
import com.example.vibes.ui.screens.SplashScreen
import com.example.vibes.ui.screens.MainScreen
import com.example.vibes.ui.screens.concert.EnhancedConcertDetailScreen
import com.example.vibes.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()

    // Determinar ruta inicial según estado de autenticación
    val startDestination = if (authState.isAuthenticated) {
        Screen.Main.route
    } else {
        Screen.Splash.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth Screens
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        // Main Screen with Bottom Navigation
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToConcertDetail = { concertId ->
                    navController.navigate(Screen.ConcertDetail.createRoute(concertId))
                },
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Concert Detail (Enhanced)
        composable(
            route = Screen.ConcertDetail.route,
            arguments = listOf(
                navArgument("concertId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val concertId = backStackEntry.arguments?.getString("concertId") ?: ""
            EnhancedConcertDetailScreen(
                concertId = concertId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // People List (temporal)
        composable(
            route = Screen.PeopleList.route,
            arguments = listOf(
                navArgument("concertId") { type = NavType.StringType }
            )
        ) {
            // PeopleListScreen() // Lo crearemos después
            androidx.compose.material3.Text("People List - Coming Soon")
        }

        // Profile (temporal)
        composable(
            route = Screen.Profile.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType }
            )
        ) {
            // ProfileScreen() // Lo crearemos después
            androidx.compose.material3.Text("Profile - Coming Soon")
        }

        // My Profile (temporal)
        composable(Screen.MyProfile.route) {
            // MyProfileScreen() // Lo crearemos después
            androidx.compose.material3.Text("My Profile - Coming Soon")
        }

        // Matches (temporal)
        composable(Screen.Matches.route) {
            // MatchesScreen() // Lo crearemos después
            androidx.compose.material3.Text("Matches - Coming Soon")
        }

        // Chats (temporal)
        composable(Screen.Chats.route) {
            // ChatsScreen() // Lo crearemos después
            androidx.compose.material3.Text("Chats - Coming Soon")
        }

        // Chat (temporal)
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType }
            )
        ) {
            // ChatScreen() // Lo crearemos después
            androidx.compose.material3.Text("Chat - Coming Soon")
        }
    }
}