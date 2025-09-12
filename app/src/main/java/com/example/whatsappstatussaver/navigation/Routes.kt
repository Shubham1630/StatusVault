package com.example.whatsappstatussaver.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Saved : Screen("saved")
    object Settings : Screen("settings")
    object Preview : Screen("preview/{statusId}") {
        fun createRoute(statusId: String) = "preview/$statusId"
    }
}

sealed class OnboardingScreen(val route: String) {
    object Welcome : OnboardingScreen("onboarding/welcome")
    object Features : OnboardingScreen("onboarding/features")
    object Permissions : OnboardingScreen("onboarding/permissions")
}


