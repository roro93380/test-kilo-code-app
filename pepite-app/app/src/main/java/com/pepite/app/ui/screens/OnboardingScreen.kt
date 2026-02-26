package com.pepite.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.components.GoldButton
import com.pepite.app.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val description: String,
    val permissions: List<PermissionItem> = emptyList(),
)

data class PermissionItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
) {
    val pages = listOf(
        OnboardingPage(
            emoji = "💎",
            title = "Bienvenue sur Pépite",
            description = "L'app qui trouve les meilleures affaires sur vos apps de shopping préférées. Scannez, analysez, profitez !",
        ),
        OnboardingPage(
            emoji = "🔐",
            title = "Permissions nécessaires",
            description = "Pour analyser vos apps de shopping, nous avons besoin de quelques permissions :",
            permissions = listOf(
                PermissionItem(
                    icon = Icons.Default.Videocam,
                    title = "📹 Enregistrement d'écran",
                    description = "Pour capturer les annonces visibles",
                ),
                PermissionItem(
                    icon = Icons.Default.Notifications,
                    title = "🔔 Notifications",
                    description = "Pour vous alerter des pépites trouvées",
                ),
                PermissionItem(
                    icon = Icons.Default.Layers,
                    title = "🫧 Superposition (Overlay)",
                    description = "Pour la bulle flottante de contrôle",
                ),
            ),
        ),
        OnboardingPage(
            emoji = "⚡",
            title = "Ajoutez la tuile rapide",
            description = "Glissez vers le bas depuis le haut de l'écran, appuyez sur ✏️ Modifier, puis glissez la tuile \"Pépite Scan\" dans vos raccourcis rapides.",
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            OnboardingPageContent(
                page = pages[page],
            )
        }

        // Bottom section with indicators and button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Page indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) Gold
                                else DarkGray
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Button
            GoldButton(
                text = if (pagerState.currentPage == pages.size - 1) "C'est parti ! 🚀" else "Suivant",
                onClick = {
                    if (pagerState.currentPage == pages.size - 1) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            )

            if (pagerState.currentPage < pages.size - 1) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onComplete) {
                    Text("Passer", color = MediumGray)
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(top = 100.dp, bottom = 180.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = page.emoji,
            fontSize = 72.sp,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = page.title,
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            color = LightGray,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
        )

        if (page.permissions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(32.dp))

            page.permissions.forEach { permission ->
                PermissionCard(permission)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PermissionCard(permission: PermissionItem) {
    Surface(
        color = DarkCard,
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = permission.title,
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Text(
                    text = permission.description,
                    color = MediumGray,
                    fontSize = 13.sp,
                )
            }
        }
    }
}
