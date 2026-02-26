package com.pepite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun PepiteDetailScreen(
    pepite: Pepite?,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onOpenListing: () -> Unit,
    onShare: () -> Unit,
) {
    if (pepite == null) {
        LoadingIndicator()
        return
    }

    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Détail",
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, "Partager", tint = Gold)
                    }
                    IconButton(onClick = onFavorite) {
                        Icon(
                            if (pepite.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            "Favoris",
                            tint = if (pepite.isFavorite) Gold else MediumGray,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Hero image area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(DarkCard),
                contentAlignment = Alignment.Center,
            ) {
                Text("💎", fontSize = 72.sp)

                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Black)
                            )
                        )
                )

                // Confidence badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    color = Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "Confiance: ${(pepite.confidenceScore * 100).toInt()}%",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
            ) {
                // Title
                Text(
                    text = pepite.title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Source & Category
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = Gold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = pepite.sourcePlatform,
                            color = Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text("•", color = MediumGray)
                    Text(pepite.category, color = MediumGray, fontSize = 14.sp)
                    Text("•", color = MediumGray)
                    Text(pepite.condition, color = MediumGray, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Price breakdown card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DarkCard,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Text(
                            "Analyse financière",
                            color = Gold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PriceRow("Prix vendeur", pepite.sellerPrice, White)
                        Spacer(modifier = Modifier.height(8.dp))
                        PriceRow("Valeur estimée", pepite.estimatedValue, LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = DarkGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        PriceRow(
                            "Profit potentiel",
                            pepite.profit,
                            if (pepite.profit >= 0) GreenProfit else RedLoss,
                            isHighlighted = true,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Description
                if (pepite.description.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DarkCard,
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                        ) {
                            Text(
                                "Description",
                                color = Gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pepite.description,
                                color = LightGray,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                GoldButton(
                    text = "Ouvrir l'annonce",
                    onClick = onOpenListing,
                    icon = Icons.Default.OpenInNew,
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedGoldButton(
                    text = if (pepite.isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                    onClick = onFavorite,
                    icon = if (pepite.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    amount: Double,
    color: Color,
    isHighlighted: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = if (isHighlighted) color else MediumGray,
            fontSize = if (isHighlighted) 16.sp else 14.sp,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = "${if (amount >= 0 && isHighlighted) "+" else ""}${String.format("%.0f", amount)}€",
            color = color,
            fontSize = if (isHighlighted) 24.sp else 18.sp,
            fontWeight = FontWeight.Black,
        )
    }
}
