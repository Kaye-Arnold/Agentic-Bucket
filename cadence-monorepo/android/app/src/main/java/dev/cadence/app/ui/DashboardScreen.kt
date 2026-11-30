package dev.cadence.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.domain.BriefingGenerator
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    tasks: List<TaskEntity>,
    speechText: String,
    onSpeechTextConsumed: () -> Unit,
    onVoice: () -> Unit,
    onAddTask: (String) -> Unit,
    onTransition: (String, TaskStatus) -> Unit,
    onReschedule: (String) -> Unit,
    onRescheduleTenMinutes: (String) -> Unit,
    onReopen: (String) -> Unit,
    onSetup: () -> Unit,
    onWrapUp: () -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    androidx.compose.runtime.LaunchedEffect(speechText) {
        if (speechText.isNotBlank()) {
            draft = speechText
            onSpeechTextConsumed()
        }
    }
    val active = tasks.count { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }
    val done = tasks.count { it.status == TaskStatus.COMPLETED }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CADENCE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text("Make today count.", style = MaterialTheme.typography.headlineLarge)
                Text(DateTimeFormatter.ofPattern("EEEE, d MMMM").format(Instant.now().atZone(ZoneId.systemDefault())), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$done / ${tasks.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("YOUR NEXT MOVE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    tasks.firstOrNull { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }?.title ?: "Choose one meaningful thing.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("$active active ${if (active == 1) "task" else "tasks"} · progress without punishment", color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(BriefingGenerator.morning(tasks), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add a task", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(120) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("What needs your attention?") },
                placeholder = { Text("e.g. Review lecture notes") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { if (draft.isNotBlank()) { onAddTask(draft); draft = "" } }, enabled = draft.isNotBlank()) { Text("Add · +1 hour") }
                OutlinedButton(onClick = onVoice) { Text("● Speak") }
            }
            Text("Voice uses the on-device recognizer when available. Text entry is always available.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        tasks.firstOrNull { it.status in setOf(TaskStatus.PENDING, TaskStatus.IN_PROGRESS) }?.let { task ->
            CheckInCard(
                task = task,
                onReady = { onTransition(task.id, if (task.status == TaskStatus.PENDING) TaskStatus.IN_PROGRESS else TaskStatus.COMPLETED) },
                onPause = { if (task.status == TaskStatus.PENDING) onRescheduleTenMinutes(task.id) else onTransition(task.id, TaskStatus.SNOOZED) },
                onSkip = { onTransition(task.id, TaskStatus.SKIPPED) }
            )
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Today's rhythm", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onWrapUp) { Text("Wrap up") }
        }
        if (tasks.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(20.dp)) {
                Text("Nothing scheduled yet. Add one task above; it stays on this device.", Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            tasks.forEach { task ->
                TaskCard(task, onTransition, onReschedule, onReopen)
            }
        }
        TextButton(onClick = onSetup, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Reminder & device setup") }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun CheckInCard(task: TaskEntity, onReady: () -> Unit, onPause: () -> Unit, onSkip: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (task.status == TaskStatus.PENDING) "QUICK CHECK-IN" else "HOW IS IT GOING?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(if (task.status == TaskStatus.PENDING) "Ready to begin ${task.title}?" else "Are you ready to close ${task.title}?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onReady) { Text(if (task.status == TaskStatus.PENDING) "I'm ready" else "It's done") }
                FilledTonalButton(onClick = onPause) { Text(if (task.status == TaskStatus.PENDING) "Need 10m" else "Pause 10m") }
                TextButton(onClick = onSkip) { Text("Skip") }
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onTransition: (String, TaskStatus) -> Unit,
    onReschedule: (String) -> Unit,
    onReopen: (String) -> Unit
) {
    val time = DateTimeFormatter.ofPattern("h:mm a").format(Instant.ofEpochMilli(task.scheduledTime).atZone(ZoneId.systemDefault()))
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("$time · ${task.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(task.status.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                when (task.status) {
                    TaskStatus.PENDING -> {
                        Button(onClick = { onTransition(task.id, TaskStatus.IN_PROGRESS) }) { Text("Start") }
                        FilledTonalButton(onClick = { onReschedule(task.id) }) { Text("+1 hour") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.IN_PROGRESS -> {
                        Button(onClick = { onTransition(task.id, TaskStatus.COMPLETED) }) { Text("Done") }
                        FilledTonalButton(onClick = { onTransition(task.id, TaskStatus.SNOOZED) }) { Text("Snooze 10m") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.SNOOZED, TaskStatus.RESCHEDULED -> {
                        Button(onClick = { onTransition(task.id, TaskStatus.IN_PROGRESS) }) { Text("Start") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.COMPLETED, TaskStatus.SKIPPED -> {
                        OutlinedButton(onClick = { onReopen(task.id) }) { Text("Reopen tomorrow") }
                    }
                }
            }
        }
    }
}
