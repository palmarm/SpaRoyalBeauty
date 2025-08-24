package com.example.composelearning.models

sealed class Screen(val route: String) {
    object Splash : Screen("splash") // Represents the splash screen
    object Login : Screen("login") // Represents the login screen
    object Signup : Screen("signup") // Represents the signup screen
    object Home : Screen("home") // Represents the home screen
    object Hair : Screen("hair") // Represents the hair services screen
    object Nails : Screen("nails") // Represents the nails services screen
    object Facial : Screen("facial") // Represents the facial services screen
    object Makeup : Screen("makeup") // Represents the makeup services screen
    object Massage : Screen("massage") // Represents the massage services screen
    object Booking : Screen("booking")
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object Confirmation : Screen("confirmation")


}