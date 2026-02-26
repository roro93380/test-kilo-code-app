package com.pepite.app.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.pepite.app.service.MediaProjectionPermissionActivity
import com.pepite.app.ui.MainViewModel
import com.pepite.app.ui.screens.*

@Composable
fun PepiteNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val tutorialShown by viewModel.tutorialShown.collectAsStateWithLifecycle()

    val allPepites by viewModel.allPepites.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val trashedItems by viewModel.trashedItems.collectAsStateWithLifecycle()
    val allScans by viewModel.allScans.collectAsStateWithLifecycle()
    val totalProfit by viewModel.totalProfit.collectAsStateWithLifecycle()
    val scanCount by viewModel.scanCount.collectAsStateWithLifecycle()
    val selectedPepite by viewModel.selectedPepite.collectAsStateWithLifecycle()
    val scanPepites by viewModel.scanPepites.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route,
    ) {
        // Splash
        composable(NavRoutes.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(NavRoutes.Onboarding.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    val dest = if (isLoggedIn) NavRoutes.Dashboard.route else NavRoutes.Login.route
                    navController.navigate(dest) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                },
                isOnboardingCompleted = onboardingCompleted,
            )
        }

        // Onboarding
        composable(NavRoutes.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    viewModel.completeOnboarding()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }

        // Login
        composable(NavRoutes.Login.route) {
            LoginScreen(
                onLogin = {
                    viewModel.login()
                    val dest = if (tutorialShown) NavRoutes.Dashboard.route else NavRoutes.Tutorial.route
                    navController.navigate(dest) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(NavRoutes.ForgotPassword.route)
                },
            )
        }

        // Register
        composable(NavRoutes.Register.route) {
            RegisterScreen(
                onRegister = {
                    viewModel.login()
                    navController.navigate(NavRoutes.Tutorial.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
            )
        }

        // Forgot Password
        composable(NavRoutes.ForgotPassword.route) {
            ForgotPasswordScreen(
                onSubmit = { },
                onBack = { navController.popBackStack() },
            )
        }

        // Tutorial
        composable(NavRoutes.Tutorial.route) {
            TutorialScreen(
                onComplete = {
                    viewModel.completeTutorial()
                    navController.navigate(NavRoutes.Dashboard.route) {
                        popUpTo(NavRoutes.Tutorial.route) { inclusive = true }
                    }
                },
            )
        }

        // Dashboard
        composable(NavRoutes.Dashboard.route) {
            DashboardScreen(
                pepites = allPepites,
                totalProfit = totalProfit,
                scanCount = scanCount,
                onStartScan = {
                    val intent = Intent(context, MediaProjectionPermissionActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                },
                onPepiteClick = { id ->
                    navController.navigate(NavRoutes.PepiteDetail.createRoute(id))
                },
                onFavorite = { id -> viewModel.setFavorite(id) },
                onTrash = { id -> viewModel.moveToTrash(id) },
                onOpenListing = { url ->
                    if (url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                },
                onNavigateToFavorites = {
                    navController.navigate(NavRoutes.Favorites.route)
                },
                onNavigateToHistory = {
                    navController.navigate(NavRoutes.History.route)
                },
                onNavigateToSettings = {
                    navController.navigate(NavRoutes.Settings.route)
                },
            )
        }

        // Results
        composable(
            route = NavRoutes.Results.route,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: 0L
            LaunchedEffect(scanId) { viewModel.loadPepitesByScan(scanId) }

            ResultsScreen(
                pepites = scanPepites,
                scanId = scanId,
                onBack = { navController.popBackStack() },
                onPepiteClick = { id ->
                    navController.navigate(NavRoutes.PepiteDetail.createRoute(id))
                },
                onFavorite = { id -> viewModel.setFavorite(id) },
                onTrash = { id -> viewModel.moveToTrash(id) },
                onOpenListing = { url ->
                    if (url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                },
            )
        }

        // Pepite Detail
        composable(
            route = NavRoutes.PepiteDetail.route,
            arguments = listOf(navArgument("pepiteId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val pepiteId = backStackEntry.arguments?.getLong("pepiteId") ?: 0L
            LaunchedEffect(pepiteId) { viewModel.loadPepiteById(pepiteId) }

            PepiteDetailScreen(
                pepite = selectedPepite,
                onBack = { navController.popBackStack() },
                onFavorite = { viewModel.toggleFavorite(pepiteId) },
                onOpenListing = {
                    selectedPepite?.sourceUrl?.let { url ->
                        if (url.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        }
                    }
                },
                onShare = { },
            )
        }

        // Favorites
        composable(NavRoutes.Favorites.route) {
            FavoritesScreen(
                favorites = favorites,
                onBack = { navController.popBackStack() },
                onPepiteClick = { id ->
                    navController.navigate(NavRoutes.PepiteDetail.createRoute(id))
                },
                onRemoveFavorite = { id -> viewModel.toggleFavorite(id) },
                onTrash = { id -> viewModel.moveToTrash(id) },
                onOpenListing = { url ->
                    if (url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                },
            )
        }

        // Trash
        composable(NavRoutes.Trash.route) {
            TrashScreen(
                trashedItems = trashedItems,
                onBack = { navController.popBackStack() },
                onRestore = { id -> viewModel.restoreFromTrash(id) },
                onEmptyTrash = { viewModel.emptyTrash() },
                onPepiteClick = { id ->
                    navController.navigate(NavRoutes.PepiteDetail.createRoute(id))
                },
            )
        }

        // History
        composable(NavRoutes.History.route) {
            HistoryScreen(
                scans = allScans,
                onBack = { navController.popBackStack() },
                onScanClick = { scanId ->
                    navController.navigate(NavRoutes.Results.createRoute(scanId))
                },
            )
        }

        // Settings
        composable(NavRoutes.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onEditProfile = { navController.navigate(NavRoutes.EditProfile.route) },
                onSubscription = { navController.navigate(NavRoutes.Subscription.route) },
                onPremium = { navController.navigate(NavRoutes.Premium.route) },
                onNotificationSettings = { navController.navigate(NavRoutes.NotificationSettings.route) },
                onHelp = { navController.navigate(NavRoutes.Help.route) },
                onTrash = { navController.navigate(NavRoutes.Trash.route) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // Edit Profile
        composable(NavRoutes.EditProfile.route) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() },
            )
        }

        // Subscription
        composable(NavRoutes.Subscription.route) {
            SubscriptionScreen(
                onBack = { navController.popBackStack() },
                onUpgrade = { navController.navigate(NavRoutes.Premium.route) },
            )
        }

        // Premium
        composable(NavRoutes.Premium.route) {
            PremiumScreen(
                onBack = { navController.popBackStack() },
                onSubscribe = { navController.popBackStack() },
            )
        }

        // Notification Settings
        composable(NavRoutes.NotificationSettings.route) {
            NotificationSettingsScreen(
                onBack = { navController.popBackStack() },
            )
        }

        // Help
        composable(NavRoutes.Help.route) {
            HelpScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
