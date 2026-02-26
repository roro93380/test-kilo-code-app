package com.pepite.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pepite.app.data.model.Pepite
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun FavoritesScreen(
    favorites: List<Pepite>,
    onBack: () -> Unit,
    onPepiteClick: (Long) -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    onTrash: (Long) -> Unit,
    onOpenListing: (String) -> Unit,
) {
    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Favoris ❤️",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (favorites.isEmpty()) {
            EmptyState(
                icon = "❤️",
                title = "Aucun favori",
                description = "Swipez à droite sur une pépite pour l'ajouter à vos favoris !",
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
                    items = favorites,
                    key = { it.id },
                ) { pepite ->
                    PepiteCard(
                        pepite = pepite,
                        onFavorite = { onRemoveFavorite(pepite.id) },
                        onTrash = { onTrash(pepite.id) },
                        onOpenListing = { onOpenListing(pepite.sourceUrl) },
                        onClick = { onPepiteClick(pepite.id) },
                    )
                }
            }
        }
    }
}
