package com.example.vibes.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Main : Screen("main")
    object Home : Screen("home")
    object ConcertDetail : Screen("concert/{concertId}") {
        fun createRoute(concertId: String) = "concert/$concertId"
    }
    object PeopleList : Screen("people/{concertId}") {
        fun createRoute(concertId: String) = "people/$concertId"
    }
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
    object MyProfile : Screen("my_profile")
    object EditProfile : Screen("edit_profile")
    object Matches : Screen("matches")
    object Chats : Screen("chats")
    object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
}