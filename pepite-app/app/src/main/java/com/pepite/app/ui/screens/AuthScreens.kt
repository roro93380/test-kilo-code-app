package com.pepite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pepite.app.ui.components.*
import com.pepite.app.ui.theme.*

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Logo
            Text("💎", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "PÉPITE",
                color = Gold,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
            )

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Connexion",
                color = White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(32.dp))

            PepiteTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                leadingIcon = Icons.Default.Email,
            )

            Spacer(modifier = Modifier.height(16.dp))

            PepiteTextField(
                value = password,
                onValueChange = { password = it },
                label = "Mot de passe",
                isPassword = true,
                leadingIcon = Icons.Default.Lock,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Mot de passe oublié ?",
                color = Gold,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onNavigateToForgotPassword() }
                    .padding(4.dp),
            )

            Spacer(modifier = Modifier.height(32.dp))

            GoldButton(
                text = "Se connecter",
                onClick = onLogin,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = DarkGray,
                )
                Text(
                    text = "  ou  ",
                    color = MediumGray,
                    fontSize = 14.sp,
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = DarkGray,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedGoldButton(
                text = "Créer un compte",
                onClick = onNavigateToRegister,
            )
        }
    }
}

@Composable
fun RegisterScreen(
    onRegister: () -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text("💎", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Inscription",
                color = White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Rejoignez les chasseurs de pépites",
                color = MediumGray,
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(32.dp))

            PepiteTextField(
                value = username,
                onValueChange = { username = it },
                label = "Nom d'utilisateur",
                leadingIcon = Icons.Default.Person,
            )

            Spacer(modifier = Modifier.height(16.dp))

            PepiteTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                leadingIcon = Icons.Default.Email,
            )

            Spacer(modifier = Modifier.height(16.dp))

            PepiteTextField(
                value = password,
                onValueChange = { password = it },
                label = "Mot de passe",
                isPassword = true,
                leadingIcon = Icons.Default.Lock,
            )

            Spacer(modifier = Modifier.height(16.dp))

            PepiteTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirmer le mot de passe",
                isPassword = true,
                leadingIcon = Icons.Default.Lock,
            )

            Spacer(modifier = Modifier.height(32.dp))

            GoldButton(
                text = "Créer mon compte",
                onClick = onRegister,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Text("Déjà un compte ? ", color = MediumGray, fontSize = 14.sp)
                Text(
                    text = "Se connecter",
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToLogin() },
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PepiteTopBar(
                title = "",
                onBackClick = onBack,
            )

            Spacer(modifier = Modifier.height(40.dp))

            if (!submitted) {
                Text("🔑", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Mot de passe oublié ?",
                    color = White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Entrez votre email et nous vous enverrons un lien de réinitialisation.",
                    color = MediumGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(32.dp))

                PepiteTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    leadingIcon = Icons.Default.Email,
                )

                Spacer(modifier = Modifier.height(32.dp))

                GoldButton(
                    text = "Envoyer le lien",
                    onClick = {
                        submitted = true
                        onSubmit()
                    },
                )
            } else {
                Text("✉️", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Email envoyé !",
                    color = White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Vérifiez votre boîte mail et suivez les instructions pour réinitialiser votre mot de passe.",
                    color = MediumGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(32.dp))

                GoldButton(
                    text = "Retour à la connexion",
                    onClick = onBack,
                )
            }
        }
    }
}
