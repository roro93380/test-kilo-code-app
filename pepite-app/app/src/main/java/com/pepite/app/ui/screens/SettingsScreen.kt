package com.pepite.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onSubscription: () -> Unit,
    onPremium: () -> Unit,
    onNotificationSettings: () -> Unit,
    onHelp: () -> Unit,
    onTrash: () -> Unit,
    onLogout: () -> Unit,
) {
    Scaffold(
        containerColor = Black,
        topBar = {
            PepiteTopBar(
                title = "Réglages ⚙️",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Section: Compte
            SectionHeader("Compte")

            SettingsItem(
                icon = Icons.Default.Person,
                title = "Modifier profil",
                subtitle = "Nom, email, avatar",
                onClick = onEditProfile,
            )

            SettingsItem(
                icon = Icons.Default.CreditCard,
                title = "Abonnement",
                subtitle = "Gérer votre plan",
                onClick = onSubscription,
            )

            SettingsItem(
                icon = Icons.Default.Star,
                title = "Passer Premium 👑",
                subtitle = "Scans illimités, analyses avancées",
                onClick = onPremium,
            )

            HorizontalDivider(color = DarkGray, modifier = Modifier.padding(horizontal = 16.dp))

            // Section: App
            SectionHeader("Application")

            SettingsItem(
                icon = Icons.Default.Notifications,
                title = "Notifications",
                subtitle = "Sons, vibrations, alertes",
                onClick = onNotificationSettings,
            )

            SettingsItem(
                icon = Icons.Default.Delete,
                title = "Corbeille",
                subtitle = "Éléments supprimés",
                onClick = onTrash,
            )

            HorizontalDivider(color = DarkGray, modifier = Modifier.padding(horizontal = 16.dp))

            // Section: Support
            SectionHeader("Support")

            SettingsItem(
                icon = Icons.Default.Help,
                title = "Aide & FAQ",
                subtitle = "Comment utiliser Pépite",
                onClick = onHelp,
            )

            SettingsItem(
                icon = Icons.Default.Info,
                title = "À propos",
                subtitle = "Version 1.0.0",
                onClick = { },
            )

            HorizontalDivider(color = DarkGray, modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Logout
            SettingsItem(
                icon = Icons.Default.Logout,
                title = "Déconnexion",
                subtitle = null,
                onClick = onLogout,
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = Gold,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}
