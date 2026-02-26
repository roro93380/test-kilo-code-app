package com.pepite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.components.GoldButton
import com.pepite.app.ui.theme.*
import kotlinx.coroutines.launch

data class TutorialStep(
    val emoji: String,
    val title: String,
    val description: String,
    val highlight: String,
)

@Composable
fun TutorialScreen(
    onComplete: () -> Unit,
) {
    val steps = listOf(
        TutorialStep(
            emoji = "📱",
            title = "Lancez un scan",
            description = "Ouvrez le volet de raccourcis rapides et appuyez sur la tuile \"Pépite Scan\", ou utilisez le bouton + SCAN dans l'app.",
            highlight = "Glissez vers le bas → Tuile Pépite",
        ),
        TutorialStep(
            emoji = "🫧",
            title = "La bulle flottante",
            description = "Une bulle apparaît sur votre écran. Naviguez dans vos apps de shopping normalement. La bulle enregistre tout !",
            highlight = "Tap = Arrêter • Appui long = Masquer",
        ),
        TutorialStep(
            emoji = "💎",
            title = "Découvrez vos pépites",
            description = "L'IA analyse votre enregistrement et trouve les meilleures affaires. Swipez pour sauvegarder ou ignorer !",
            highlight = "Swipe droite = ❤️ • Swipe gauche = 🗑️",
        ),
    )

    val pagerState = rememberPagerState(pageCount = { steps.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black.copy(alpha = 0.95f)),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            TutorialStepContent(step = steps[page])
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Step indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(steps.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) Gold else DarkGray
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GoldButton(
                text = if (pagerState.currentPage == steps.size - 1) "Commencer ! 🎉" else "Suivant",
                onClick = {
                    if (pagerState.currentPage == steps.size - 1) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun TutorialStepContent(step: TutorialStep) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(top = 120.dp, bottom = 160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = step.emoji,
            fontSize = 80.sp,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = step.title,
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = step.description,
            color = LightGray,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Highlight card
        Surface(
            color = Gold.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = step.highlight,
                color = Gold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
