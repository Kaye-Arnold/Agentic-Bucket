package dev.cadence.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.domain.BriefingGenerator

@Composable
fun WrapUpScreen(tasks: List<TaskEntity>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Close the loop.", style = MaterialTheme.typography.headlineLarge)
        Text(BriefingGenerator.evening(tasks), style = MaterialTheme.typography.bodyLarge)
        Text("A useful review", style = MaterialTheme.typography.titleLarge)
        Text("What moved forward? What got in the way? What is the smallest next step?", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onBack) { Text("Back to today") }
    }
}
