package dev.cadence.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.service.NotificationHelper
import dev.cadence.app.service.TaskScheduler
import dev.cadence.app.service.TtsService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TaskScheduler.ACTION_TASK_REMINDER) return
        val taskId = intent.getStringExtra(TaskScheduler.EXTRA_TASK_ID) ?: return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val task = AppDatabase.getInstance(context).taskDao().getById(taskId) ?: return@launch
                withContext(Dispatchers.Main) {
                    // TTS coordinates its own asynchronous lifetime and posts a notification on failure.
                    TtsService(context.applicationContext).announceOrNotify(task)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
