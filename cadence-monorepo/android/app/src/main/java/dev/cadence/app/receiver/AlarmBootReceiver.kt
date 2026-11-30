package dev.cadence.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.service.TaskScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Re-registers local alarms after reboot, clock/zone changes, and exact-alarm permission grants. */
class AlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val accepted = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )
        if (intent.action !in accepted) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val scheduler = TaskScheduler(context.applicationContext)
                db.taskDao().getAlarmEligibleTasks().forEach(scheduler::schedule)
            } finally {
                pending.finish()
            }
        }
    }
}
