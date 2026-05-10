package com.madlab.deifa_vault.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object PinSetup : Screen("pin_setup_screen")
    object Login : Screen("login_screen")
    object Home : Screen("home_screen")
    object MediaViewer : Screen("media_viewer_screen")
    object Settings : Screen("settings_screen")

    // ADD THIS NEW LINE:
    object SecurityCheck : Screen("security_check_screen")

    object ChangePassword : Screen("change_password_screen")

    object UpdateAnswers : Screen("update_answers_screen")
}