package com.pepite.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.data.model.Scan
import com.pepite.app.data.model.ScanStatus
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    scans: List<Scan>,
    onBack: () -> Unit,
    onScanClick: (Long) -> Unit,
) {
    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Historique 🕒",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (scans.isEmpty()) {
            EmptyState(
                icon = "🕒",
                title = "Aucun historique",
                description = "Vos scans précédents apparaîtront ici.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = scans,
                    key = { it.id },
                ) { scan ->
                    ScanHistoryCard(
                        scan = scan,
                        onClick = { onScanClick(scan.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanHistoryCard(
    scan: Scan,
    onClick: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Status icon
            Surface(
                color = when (scan.status) {
                    ScanStatus.COMPLETED -> GreenProfit.copy(alpha = 0.15f)
                    ScanStatus.FAILED -> RedLoss.copy(alpha = 0.15f)
                    else -> Gold.copy(alpha = 0.15f)
                },
                shape = RoundedCornerShape(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when (scan.status) {
                            ScanStatus.COMPLETED -> "✅"
                            ScanStatus.FAILED -> "❌"
                            ScanStatus.ANALYZING -> "🔍"
                            ScanStatus.RECORDING -> "🔴"
                            ScanStatus.COMPRESSING -> "📦"
                        },
                        fontSize = 24.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Scan #${scan.id}",
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Text(
                    text = dateFormat.format(Date(scan.createdAt)),
                    color = MediumGray,
                    fontSize = 13.sp,
                )
                if (scan.status == ScanStatus.COMPLETED) {
                    Text(
                        text = "${scan.pepiteCount} pépites • ${String.format("%.0f", scan.duration / 1000.0)}s",
                        color = LightGray,
                        fontSize = 12.sp,
                    )
                }
            }

            if (scan.status == ScanStatus.COMPLETED && scan.totalProfit > 0) {
                ProfitBadge(profit = scan.totalProfit)
            }
        }
    }
}
