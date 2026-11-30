package dev.cadence.app.domain

import dev.cadence.app.data.TaskStatus

/** Single source of truth for allowed task transitions. */
object TaskStateMachine {
    private val transitions = mapOf(
        TaskStatus.PENDING to setOf(TaskStatus.IN_PROGRESS, TaskStatus.SKIPPED, TaskStatus.RESCHEDULED),
        TaskStatus.IN_PROGRESS to setOf(TaskStatus.COMPLETED, TaskStatus.SNOOZED, TaskStatus.SKIPPED),
        TaskStatus.COMPLETED to setOf(TaskStatus.PENDING),
        TaskStatus.SKIPPED to setOf(TaskStatus.PENDING),
        // Recovery edges keep the two timed holding states actionable after their reminder fires.
        TaskStatus.SNOOZED to setOf(TaskStatus.IN_PROGRESS, TaskStatus.SKIPPED),
        TaskStatus.RESCHEDULED to setOf(TaskStatus.IN_PROGRESS, TaskStatus.SKIPPED)
    )

    fun canTransition(from: TaskStatus, to: TaskStatus): Boolean = to in transitions[from].orEmpty()
    fun allowedFrom(status: TaskStatus): Set<TaskStatus> = transitions[status].orEmpty()
}
