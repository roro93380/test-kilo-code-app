package com.pepite.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun TrashScreen(
    trashedItems: List<Pepite>,
    onBack: () -> Unit,
    onRestore: (Long) -> Unit,
    onEmptyTrash: () -> Unit,
    onPepiteClick: (Long) -> Unit,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Corbeille 🗑️",
                onBackClick = onBack,
                actions = {
                    if (trashedItems.isNotEmpty()) {
                        IconButton(onClick = { showConfirmDialog = true }) {
                            Icon(Icons.Default.DeleteForever, "Vider", tint = RedLoss)
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (trashedItems.isEmpty()) {
            EmptyState(
                icon = "🗑️",
                title = "Corbeille vide",
                description = "Les pépites ignorées apparaîtront ici.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(
                    items = trashedItems,
                    key = { it.id },
                ) { pepite ->
                    PepiteCard(
                        pepite = pepite,
                        onFavorite = { onRestore(pepite.id) },
                        onTrash = { /* Already trashed */ },
                        onOpenListing = { },
                        onClick = { onPepiteClick(pepite.id) },
                    )
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Vider la corbeille ?", color = White) },
            text = { Text("Cette action est irréversible.", color = LightGray) },
            confirmButton = {
                TextButton(onClick = {
                    onEmptyTrash()
                    showConfirmDialog = false
                }) {
                    Text("Vider", color = RedLoss)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Annuler", color = MediumGray)
                }
            },
            containerColor = DarkCard,
        )
    }
}
