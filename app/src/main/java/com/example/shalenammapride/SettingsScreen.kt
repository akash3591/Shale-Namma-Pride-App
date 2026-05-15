package com.example.shalenammapride

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.shalenammapride.ui.LoginActivity
import com.example.shalenammapride.ui.theme.ThemeManager

@Composable
fun SettingsScreen() {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)
    var isKannada by remember { mutableStateOf(false) }

    Button(onClick = { isKannada = !isKannada }) {
        Text(if (isKannada) "Switch to English" else "ಕನ್ನಡಕ್ಕೆ ಬದಲಿಸಿ")
    }
    // ✅ USE GLOBAL STATE DIRECTLY
    val isDark = ThemeManager.isDarkMode.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.primary.copy(0.1f)
                    )
                )
            )
            .padding(20.dp)
    ) {

        // 🔥 TITLE
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(25.dp))

        // 🔥 APPEARANCE
        Text("Appearance", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text("🌙 Dark Mode")

                Switch(
                    checked = isDark,
                    onCheckedChange = {
                        // ✅ CORRECT METHOD
                        ThemeManager.toggle(context)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // 🔥 ACCOUNT
        Text("Account", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {

            TextButton(
                onClick = {
                    prefs.edit().clear().apply()
                    context.startActivity(Intent(context, LoginActivity::class.java))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // 🔥 ABOUT
        Text("About", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("App Name: ShaleNammaPride")
                Text("Version: 1.0")
            }
        }
    }
}