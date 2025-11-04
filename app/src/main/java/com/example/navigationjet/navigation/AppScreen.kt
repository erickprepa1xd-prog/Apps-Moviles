package com.example.navigationjet.navigation

sealed class AppScreen(val route: String) {
    object Home : AppScreen("home")

    object UserDetail : AppScreen("user_detail/{userId}") {
        fun createRoute(userId: String) = "user_detail/$userId"
    }
}