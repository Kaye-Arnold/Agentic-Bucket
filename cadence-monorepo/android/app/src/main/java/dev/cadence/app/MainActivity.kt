package dev.cadence.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberCoroutineScope
import dev.cadence.app.service.SpeechService
import dev.cadence.app.service.DeviceSettingsHelper
import dev.cadence.app.ui.DashboardScreen
import dev.cadence.app.ui.MainViewModel
import dev.cadence.app.ui.OnboardingScreen
import dev.cadence.app.ui.WrapUpScreen
import dev.cadence.app.ui.theme.CadenceTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CadenceTheme {
                val tasks by viewModel.tasks.collectAsStateWithLifecycle()
                var page by rememberSaveable { mutableStateOf("dashboard") }
                var speechText by remember { mutableStateOf("") }
                var spokenEnabled by remember { mutableStateOf(viewModel.spokenRemindersEnabled) }
                val scope = rememberCoroutineScope()
                val speechService = remember { SpeechService(applicationContext) }

                val runSpeech: () -> Unit = {
                    scope.launch {
                        speechText = speechService.listenForCommand().orEmpty()
                    }
                }
                val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted) runSpeech()
                }
                val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

                fun askForNotifications() {
                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                            this@MainActivity, Manifest.permission.POST_NOTIFICATIONS
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }


                Surface(color = MaterialTheme.colorScheme.surface) {
                    Scaffold { insets ->
                        Box(Modifier.padding(insets)) {
                        when (page) {
                            "setup" -> OnboardingScreen(
                                onNotifications = ::askForNotifications,
                                onExactAlarms = { DeviceSettingsHelper.openExactAlarmSettings(this@MainActivity) },
                                onBatterySettings = { DeviceSettingsHelper.openBatteryOptimizationSettings(this@MainActivity) },
                                onDndSettings = { DeviceSettingsHelper.openDoNotDisturbAccessSettings(this@MainActivity) },
                                spokenRemindersEnabled = spokenEnabled,
                                onSpokenRemindersChanged = {
                                    spokenEnabled = it
                                    viewModel.setSpokenRemindersEnabled(it)
                                },
                                onBack = { page = "dashboard" }
                            )
                            "wrap" -> WrapUpScreen(tasks = tasks, onBack = { page = "dashboard" })
                            else -> DashboardScreen(
                                tasks = tasks,
                                speechText = speechText,
                                onSpeechTextConsumed = { speechText = "" },
                                onVoice = {
                                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                        runSpeech()
                                    } else {
                                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                onAddTask = { title -> viewModel.addTask(title) },
                                onTransition = { id, status -> viewModel.transition(id, status) },
                                onReschedule = { id -> viewModel.rescheduleOneHour(id) },
                                onRescheduleTenMinutes = { id -> viewModel.rescheduleTenMinutes(id) },
                                onReopen = { id -> viewModel.reopenTomorrow(id) },
                                onSetup = { page = "setup" },
                                onWrapUp = { page = "wrap" }
                            )
                        }
                        }
                    }
                }
            }
        }
    }
}
