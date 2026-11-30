package dev.cadence.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.receiver.AlarmReceiver

/** Uses exact alarms only when the user has granted special access; otherwise schedules inexactly. */
class TaskScheduler(private val context: Context) {
    enum class Precision { EXACT, INEXACT_FALLBACK }

    fun schedule(task: TaskEntity): Precision? {
        if (task.status !in setOf(TaskStatus.PENDING, TaskStatus.SNOOZED, TaskStatus.RESCHEDULED)) {
            cancel(task.id)
            return null
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return null
        val pendingIntent = pendingIntent(task.id)
        val triggerAt = maxOf(task.scheduledTime, System.currentTimeMillis() + 1_000L)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                Precision.EXACT
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                Precision.INEXACT_FALLBACK
            }
        } catch (_: SecurityException) {
            // Permission can be revoked between canScheduleExactAlarms() and the exact call.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            Precision.INEXACT_FALLBACK
        }
    }

    fun cancel(taskId: String) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        manager.cancel(pendingIntent(taskId))
    }

    private fun pendingIntent(taskId: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
            data = Uri.parse("cadence://reminder/$taskId")
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_TASK_REMINDER = "dev.cadence.app.action.TASK_REMINDER"
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
