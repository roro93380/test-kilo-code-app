package com.pepite.app.ui.navigation

sealed class NavRoutes(val route: String) {
    data object Splash : NavRoutes("splash")
    data object Onboarding : NavRoutes("onboarding")
    data object Login : NavRoutes("login")
    data object Register : NavRoutes("register")
    data object ForgotPassword : NavRoutes("forgot_password")
    data object Tutorial : NavRoutes("tutorial")
    data object Dashboard : NavRoutes("dashboard")
    data object Results : NavRoutes("results/{scanId}") {
        fun createRoute(scanId: Long) = "results/$scanId"
    }
    data object PepiteDetail : NavRoutes("pepite/{pepiteId}") {
        fun createRoute(pepiteId: Long) = "pepite/$pepiteId"
    }
    data object Favorites : NavRoutes("favorites")
    data object Trash : NavRoutes("trash")
    data object History : NavRoutes("history")
    data object Settings : NavRoutes("settings")
    data object EditProfile : NavRoutes("edit_profile")
    data object Subscription : NavRoutes("subscription")
    data object Premium : NavRoutes("premium")
    data object NotificationSettings : NavRoutes("notification_settings")
    data object Help : NavRoutes("help")
}
