package com.pepite.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.pepite.app.ui.MainViewModel
import com.pepite.app.ui.navigation.NavRoutes
import com.pepite.app.ui.navigation.PepiteNavGraph
import com.pepite.app.ui.theme.Black
import com.pepite.app.ui.theme.PepiteTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PepiteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Black,
                ) {
                    val navController = rememberNavController()

                    PepiteNavGraph(
                        navController = navController,
                        viewModel = viewModel,
                    )

                    // Handle deep link from notification
                    handleIntent(intent, navController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun handleIntent(intent: Intent?, navController: androidx.navigation.NavHostController) {
        intent?.let {
            val navigateTo = it.getStringExtra("navigate_to")
            val scanId = it.getLongExtra("scan_id", -1L)

            if (navigateTo == "results" && scanId > 0) {
                navController.navigate(NavRoutes.Results.createRoute(scanId)) {
                    launchSingleTop = true
                }
            }
        }
    }
}
