package com.pepite.app.ui.screens

import androidx.compose.foundation.background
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
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    pepites: List<Pepite>,
    totalProfit: Double,
    scanCount: Int,
    onStartScan: () -> Unit,
    onPepiteClick: (Long) -> Unit,
    onFavorite: (Long) -> Unit,
    onTrash: (Long) -> Unit,
    onOpenListing: (String) -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DarkSurface,
            ) {
                // Drawer header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(24.dp),
                ) {
                    Text("💎", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("PÉPITE", color = Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Chasseur de pépites", color = MediumGray, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Favorite, null, tint = Gold) },
                    label = { Text("Favoris", color = White) },
                    selected = false,
                    onClick = onNavigateToFavorites,
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = DarkSurface,
                    ),
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.History, null, tint = Gold) },
                    label = { Text("Historique", color = White) },
                    selected = false,
                    onClick = onNavigateToHistory,
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = DarkSurface,
                    ),
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, null, tint = Gold) },
                    label = { Text("Réglages", color = White) },
                    selected = false,
                    onClick = onNavigateToSettings,
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = DarkSurface,
                    ),
                )
            }
        },
    ) {
        Scaffold(
            containerColor = Black,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Mes Chasses",
                            fontWeight = FontWeight.Bold,
                            color = White,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            kotlinx.coroutines.MainScope().launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(Icons.Default.Menu, "Menu", tint = Gold)
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToFavorites) {
                            Icon(Icons.Default.Favorite, "Favoris", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Black),
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onStartScan,
                    containerColor = Gold,
                    contentColor = Black,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("+ SCAN", fontWeight = FontWeight.Bold)
                }
            },
        ) { padding ->
            if (pepites.isEmpty()) {
                // Empty state
                EmptyState(
                    icon = "🔍",
                    title = "Aucune pépite trouvée",
                    description = "Lancez votre premier scan pour découvrir des pépites cachées dans vos apps de shopping !",
                    actionText = "Lancer un scan",
                    onAction = onStartScan,
                    modifier = Modifier.padding(padding),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    // Stats header
                    item {
                        StatsHeader(
                            totalProfit = totalProfit,
                            pepiteCount = pepites.size,
                            scanCount = scanCount,
                        )
                    }

                    // Pepite cards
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

                    // Bottom spacing for FAB
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsHeader(
    totalProfit: Double,
    pepiteCount: Int,
    scanCount: Int,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = DarkCard,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatItem(
                value = "+${String.format("%.0f", totalProfit)}€",
                label = "Profit total",
                color = GreenProfit,
            )
            StatItem(
                value = "$pepiteCount",
                label = "Pépites",
                color = Gold,
            )
            StatItem(
                value = "$scanCount",
                label = "Scans",
                color = LightGray,
            )
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
        )
        Text(
            text = label,
            color = MediumGray,
            fontSize = 12.sp,
        )
    }
}
