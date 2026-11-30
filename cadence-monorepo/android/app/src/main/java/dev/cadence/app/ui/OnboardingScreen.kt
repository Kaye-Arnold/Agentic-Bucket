package dev.cadence.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onNotifications: () -> Unit,
    onExactAlarms: () -> Unit,
    onBatterySettings: () -> Unit,
    onDndSettings: () -> Unit,
    spokenRemindersEnabled: Boolean,
    onSpokenRemindersChanged: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Set up reliable prompts", style = MaterialTheme.typography.headlineLarge)
        Text("Cadence stores your tasks on this phone. Android and HiOS still control when background reminders can appear.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        SetupCard("1 · Notifications", "Allow Cadence notifications. Without this, silent fallback prompts cannot appear.", "Allow notifications", onNotifications)
        SetupCard("2 · Alarms & reminders", "Grant exact-alarm access for the closest available timing. If denied, Cadence uses an inexact idle-compatible alarm; delivery may be delayed.", "Open alarm access", onExactAlarms)
        SetupCard("3 · Battery & HiOS", "On TECNO/HiOS, review battery optimization, Auto-start and DuraSpeed/background restrictions. Labels vary by HiOS build; do not force-stop Cadence.", "Battery settings", onBatterySettings)
        SetupCard("4 · Do Not Disturb (optional)", "Allow Notification Policy Access so Cadence can read whether DND is active. Cadence never changes your DND policy. Without this access, spoken reminders stay off and the silent notification fallback is used.", "Open DND access", onDndSettings)
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Spoken reminders", style = MaterialTheme.typography.titleMedium)
                Text("Turn this off to use notifications only.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = spokenRemindersEnabled, onCheckedChange = onSpokenRemindersChanged)
        }
        Text("Voice is optional. Cadence only starts recognition after you press Speak and uses the on-device recognizer when the device reports it is available. Otherwise, type instead.", style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onBack) { Text("Back to today") }
    }
}

@Composable
private fun SetupCard(title: String, body: String, action: String, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onClick) { Text(action) }
        }
    }
}
