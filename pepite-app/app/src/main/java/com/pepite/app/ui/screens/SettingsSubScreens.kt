package com.pepite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    var username by remember { mutableStateOf("Chasseur") }
    var email by remember { mutableStateOf("chasseur@pepite.app") }

    Scaffold(
        containerColor = Black,
        topBar = { PepiteTopBar(title = "Modifier profil ✏️", onBackClick = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier.size(100.dp).clip(CircleShape).background(DarkCard),
                contentAlignment = Alignment.Center,
            ) { Text("👤", fontSize = 48.sp) }
            TextButton(onClick = { }) { Text("Changer la photo", color = Gold) }
            Spacer(modifier = Modifier.height(24.dp))
            PepiteTextField(value = username, onValueChange = { username = it }, label = "Nom d'utilisateur", leadingIcon = Icons.Default.Person)
            Spacer(modifier = Modifier.height(16.dp))
            PepiteTextField(value = email, onValueChange = { email = it }, label = "Email", leadingIcon = Icons.Default.Email)
            Spacer(modifier = Modifier.height(32.dp))
            GoldButton(text = "Sauvegarder", onClick = onSave)
        }
    }
}

@Composable
fun SubscriptionScreen(onBack: () -> Unit, onUpgrade: () -> Unit) {
    Scaffold(
        containerColor = Black,
        topBar = { PepiteTopBar(title = "Abonnement 💳", onBackClick = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(modifier = Modifier.fillMaxWidth(), color = DarkCard, shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📦", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plan Gratuit", color = White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("3 scans / jour", color = MediumGray, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Surface(modifier = Modifier.fillMaxWidth(), color = DarkCard, shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Utilisation aujourd'hui", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { 0.33f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Gold, trackColor = DarkGray,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1/3 scans utilisés", color = MediumGray, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            GoldButton(text = "Passer Premium 👑", onClick = onUpgrade)
        }
    }
}

@Composable
fun PremiumScreen(onBack: () -> Unit, onSubscribe: () -> Unit) {
    Scaffold(
        containerColor = Black,
        topBar = { PepiteTopBar(title = "", onBackClick = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("👑", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Pépite Premium", color = Gold, fontWeight = FontWeight.Black, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Débloquez tout le potentiel", color = LightGray, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(32.dp))

            listOf(
                "♾️" to "Scans illimités", "🧠" to "Analyse IA avancée",
                "📊" to "Statistiques détaillées", "🔔" to "Alertes en temps réel",
                "💎" to "Détection multi-plateformes", "🚀" to "Priorité de traitement",
                "🎯" to "Filtres personnalisés", "📱" to "Support prioritaire",
            ).forEach { (emoji, text) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text, color = White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                shape = RoundedCornerShape(24.dp), color = DarkCard,
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("9,99€ / mois", color = Gold, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    Text("ou 79,99€ / an (économisez 33%)", color = MediumGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    GoldButton(text = "Commencer l'essai gratuit", onClick = onSubscribe)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("7 jours d'essai gratuit • Annulez à tout moment", color = MediumGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun NotificationSettingsScreen(onBack: () -> Unit) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var scanCompleteNotif by remember { mutableStateOf(true) }
    var pepiteFoundNotif by remember { mutableStateOf(true) }

    val switchColors = SwitchDefaults.colors(checkedThumbColor = Gold, checkedTrackColor = GoldDark.copy(alpha = 0.5f))

    Scaffold(
        containerColor = Black,
        topBar = { PepiteTopBar(title = "Notifications 🔔", onBackClick = onBack) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            SettingsItem(icon = Icons.Default.Notifications, title = "Notifications", subtitle = "Activer/désactiver", onClick = { notificationsEnabled = !notificationsEnabled },
                trailing = { Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it }, colors = switchColors) })
            HorizontalDivider(color = DarkGray, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(icon = Icons.Default.VolumeUp, title = "Sons", subtitle = "Son de pièce d'or", onClick = { soundEnabled = !soundEnabled },
                trailing = { Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it }, colors = switchColors) })
            SettingsItem(icon = Icons.Default.Vibration, title = "Vibrations", subtitle = "Retour haptique", onClick = { vibrationEnabled = !vibrationEnabled },
                trailing = { Switch(checked = vibrationEnabled, onCheckedChange = { vibrationEnabled = it }, colors = switchColors) })
            HorizontalDivider(color = DarkGray, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(icon = Icons.Default.CheckCircle, title = "Scan terminé", subtitle = "Notification quand l'analyse est finie", onClick = { scanCompleteNotif = !scanCompleteNotif },
                trailing = { Switch(checked = scanCompleteNotif, onCheckedChange = { scanCompleteNotif = it }, colors = switchColors) })
            SettingsItem(icon = Icons.Default.Diamond, title = "Pépite trouvée", subtitle = "Alerte quand une pépite est détectée", onClick = { pepiteFoundNotif = !pepiteFoundNotif },
                trailing = { Switch(checked = pepiteFoundNotif, onCheckedChange = { pepiteFoundNotif = it }, colors = switchColors) })
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    val faqs = listOf(
        "Comment lancer un scan ?" to "Ouvrez le volet de raccourcis rapides Android et appuyez sur la tuile \"Pépite Scan\", ou utilisez le bouton + SCAN dans l'app.",
        "Comment fonctionne l'analyse ?" to "Pépite enregistre votre écran pendant que vous naviguez dans vos apps de shopping. L'IA analyse ensuite la vidéo pour détecter les bonnes affaires.",
        "Mes données sont-elles sécurisées ?" to "Oui ! Les enregistrements sont traités localement et envoyés de manière chiffrée. Ils sont supprimés après traitement.",
        "Comment ajouter la tuile rapide ?" to "Glissez vers le bas, appuyez sur ✏️ Modifier, puis glissez la tuile \"Pépite Scan\" dans vos raccourcis.",
        "Que signifie le score de confiance ?" to "C'est le niveau de certitude de l'IA sur l'estimation du prix.",
        "Comment passer Premium ?" to "Allez dans Réglages > Abonnement > Passer Premium. 7 jours d'essai gratuit.",
    )

    Scaffold(
        containerColor = Black,
        topBar = { PepiteTopBar(title = "Aide 🆘", onBackClick = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            faqs.forEach { (question, answer) ->
                FaqItem(question = question, answer = answer)
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Surface(modifier = Modifier.fillMaxWidth(), color = DarkCard, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💬", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Besoin d'aide ?", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Contactez-nous à support@pepite.app", color = MediumGray, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        onClick = { expanded = !expanded },
        color = DarkCard,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(question, color = White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null, tint = Gold,
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(answer, color = LightGray, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
    }
}
