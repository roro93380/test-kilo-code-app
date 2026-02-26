package com.pepite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun ResultsScreen(
    pepites: List<Pepite>,
    scanId: Long,
    onBack: () -> Unit,
    onPepiteClick: (Long) -> Unit,
    onFavorite: (Long) -> Unit,
    onTrash: (Long) -> Unit,
    onOpenListing: (String) -> Unit,
) {
    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Résultats du scan",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (pepites.isEmpty()) {
            EmptyState(
                icon = "🔍",
                title = "Aucune pépite trouvée",
                description = "Ce scan n'a pas détecté d'affaires intéressantes. Essayez de scanner d'autres annonces !",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                // Summary card
                item {
                    ScanSummaryCard(
                        pepiteCount = pepites.size,
                        totalProfit = pepites.sumOf { it.profit },
                    )
                }

                items(
                    items = pepites,
                    key = { it.id },
                ) { pepite ->
                    PepiteCard(
                        pepite = pepite,
                        onFavorite = { onFavorite(pepite.id) },
                        onTrash = { onTrash(pepite.id) },
                        onOpenListing = { onOpenListing(pepite.sourceUrl) },
                        onClick = { onPepiteClick(pepite.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanSummaryCard(
    pepiteCount: Int,
    totalProfit: Double,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = DarkCard,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("💎", fontSize = 40.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$pepiteCount pépites détectées !",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "+${String.format("%.0f", totalProfit)}€ de profit potentiel",
                color = GreenProfit,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }
    }
}
