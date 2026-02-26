package com.pepite.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    isOnboardingCompleted: Boolean,
) {
    val scale = remember { Animatable(0.3f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animate logo
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(500),
        )

        delay(1500)

        if (isOnboardingCompleted) {
            onNavigateToDashboard()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Animated logo
            Text(
                text = "💎",
                fontSize = 80.sp,
                modifier = Modifier.scale(scale.value),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // App name
            Text(
                text = "PÉPITE",
                color = Gold,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                modifier = Modifier.alpha(alpha.value),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Trouvez les pépites cachées",
                color = MediumGray,
                fontSize = 14.sp,
                modifier = Modifier.alpha(alpha.value),
            )
        }
    }
}
