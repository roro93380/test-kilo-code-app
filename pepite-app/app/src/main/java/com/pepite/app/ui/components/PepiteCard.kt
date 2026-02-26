package com.pepite.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun PepiteCard(
    pepite: Pepite,
    onFavorite: () -> Unit,
    onTrash: () -> Unit,
    onOpenListing: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    val swipeThreshold = 150f
    val isSwiping = offsetX != 0f

    val backgroundColor by animateColorAsState(
        targetValue = when {
            offsetX > swipeThreshold -> SwipeSaveGreen.copy(alpha = 0.3f)
            offsetX < -swipeThreshold -> SwipeDeleteRed.copy(alpha = 0.3f)
            else -> Color.Transparent
        },
        label = "swipeBg",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Swipe background indicators
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(20.dp))
                .background(backgroundColor),
            contentAlignment = if (offsetX > 0) Alignment.CenterStart else Alignment.CenterEnd,
        ) {
            if (offsetX > swipeThreshold) {
                Row(
                    modifier = Modifier.padding(start = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Favorite, "Favoris", tint = SwipeSaveGreen, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sauvegarder", color = SwipeSaveGreen, fontWeight = FontWeight.Bold)
                }
            } else if (offsetX < -swipeThreshold) {
                Row(
                    modifier = Modifier.padding(end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Ignorer", color = SwipeDeleteRed, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Delete, "Supprimer", tint = SwipeDeleteRed, modifier = Modifier.size(32.dp))
                }
            }
        }

        // Main card
        Card(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                offsetX > swipeThreshold -> onFavorite()
                                offsetX < -swipeThreshold -> onTrash()
                            }
                            offsetX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            offsetX += dragAmount
                        },
                    )
                },
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Column {
                // Image placeholder with gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(DarkCardElevated),
                ) {
                    // Placeholder for product image
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("💎", fontSize = 48.sp)
                    }

                    // Gradient overlay at bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DarkCard)
                                )
                            )
                    )

                    // Floating price banner
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PriceBadge(price = pepite.sellerPrice, label = "Prix vendeur")
                        Text("→", color = MediumGray, fontSize = 20.sp)
                        ProfitBadge(profit = pepite.profit)
                    }

                    // Confidence badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${(pepite.confidenceScore * 100).toInt()}%",
                            color = Gold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                // Content
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = pepite.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = Gold.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = pepite.sourcePlatform,
                                color = Gold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = pepite.category,
                            color = MediumGray,
                            fontSize = 12.sp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = pepite.condition,
                            color = MediumGray,
                            fontSize = 12.sp,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action button
                    Button(
                        onClick = onOpenListing,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold.copy(alpha = 0.15f),
                            contentColor = Gold,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            Icons.Default.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Ouvrir l'annonce",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
