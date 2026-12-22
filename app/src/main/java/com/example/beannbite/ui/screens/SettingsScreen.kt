package com.example.beannbite.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.data.OrderNotifier
import com.example.beannbite.model.AppSettings
import com.example.beannbite.ui.components.*

@Composable
fun SettingsScreen(
    settings: AppSettings,
    darkTheme: Boolean,
    onSettingsChange: (AppSettings) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        onSettingsChange(settings.copy(notificationsEnabled = granted))
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Settings", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Panel {
                SettingRow(
                    painterResource(R.drawable.ic_moon), "Dark theme", "Easier on the eyes at night", darkTheme
                ) { onSettingsChange(settings.copy(isDarkTheme = it)) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    rememberVectorPainter(Icons.Default.Notifications),
                    "Order notifications",
                    if (permissionDenied) "Blocked. Allow notifications for Bean & Bite in your phone's settings."
                    else "Get a confirmation when you place an order",
                    settings.notificationsEnabled
                ) { enable ->
                    if (enable && !OrderNotifier.hasPermission(context) && Build.VERSION.SDK_INT >= 33) {
                        requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSettingsChange(settings.copy(notificationsEnabled = enable))
                    }
                }
            }
            Panel {
                Text("About Bean & Bite", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Coffee, baking and hot food, ordered from your phone. Version 1.0.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SecondaryButton("Log out", { confirmLogout = true }, Modifier.fillMaxWidth())
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Your orders and favorites stay on this phone for when you log back in with the same email.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogout() }) {
                    Text("Log out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Stay logged in") } }
        )
    }
}

@Composable
private fun SettingRow(
    icon: Painter,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
