package dev.cadence.app.data

import android.content.Context
import dev.cadence.app.domain.TaskStateMachine
import dev.cadence.app.service.TaskScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TaskRepository(context: Context, private val dao: TaskDao) {
    private val scheduler = TaskScheduler(context.applicationContext)

    fun observeToday(): Flow<List<TaskEntity>> = flow {
        // Resolve the current day at collection time, not repository construction time.
        // A resumed screen after midnight or a timezone change therefore binds fresh bounds.
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        emitAll(dao.observeForDay(start, end))
    }

    suspend fun add(title: String, scheduledTime: Long = System.currentTimeMillis() + 60 * 60_000L) {
        val clean = title.trim().take(120)
        require(clean.isNotEmpty()) { "Task title cannot be empty." }
        val task = TaskEntity(title = clean, scheduledTime = scheduledTime)
        dao.insert(task)
        scheduler.schedule(task)
    }

    suspend fun transition(id: String, target: TaskStatus, customTime: Long? = null): Boolean {
        val current = dao.getById(id) ?: return false
        if (!TaskStateMachine.canTransition(current.status, target)) return false
        val nextTime = when (target) {
            TaskStatus.SNOOZED -> System.currentTimeMillis() + 10 * 60_000L
            TaskStatus.RESCHEDULED -> customTime ?: return false
            else -> current.scheduledTime
        }
        val changed = dao.transitionIfCurrent(id, current.status, target, nextTime) == 1
        if (changed) {
            val updated = current.copy(status = target, scheduledTime = nextTime)
            if (target in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED, TaskStatus.IN_PROGRESS)) {
                scheduler.cancel(id)
            } else {
                scheduler.schedule(updated)
            }
        }
        return changed
    }

    /** One tap from COMPLETED or SKIPPED reopens the item for tomorrow at its prior local clock time. */
    suspend fun reopenForTomorrow(id: String): Boolean {
        val current = dao.getById(id) ?: return false
        if (!TaskStateMachine.canTransition(current.status, TaskStatus.PENDING)) return false
        val zone = ZoneId.systemDefault()
        val previousTime = Instant.ofEpochMilli(current.scheduledTime).atZone(zone).toLocalTime()
        val tomorrow = LocalDate.now(zone).plusDays(1)
        val next = tomorrow.atTime(previousTime).atZone(zone).toInstant().toEpochMilli()
        val changed = dao.transitionIfCurrent(id, current.status, TaskStatus.PENDING, next) == 1
        if (changed) scheduler.schedule(current.copy(status = TaskStatus.PENDING, scheduledTime = next))
        return changed
    }

    suspend fun rescheduleOneHour(id: String): Boolean = transition(
        id,
        TaskStatus.RESCHEDULED,
        System.currentTimeMillis() + 60 * 60_000L
    )
}
