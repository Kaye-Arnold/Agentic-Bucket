package dev.cadence.app.domain

import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus

/** Deterministic, local-only copy. No network, model, random seed, or account dependency. */
object BriefingGenerator {
    fun morning(tasks: List<TaskEntity>): String {
        val open = tasks.count { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }
        val first = tasks.firstOrNull { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }
        return when {
            tasks.isEmpty() -> "A clear page. Add one meaningful task and give it a time."
            open == 0 -> "You have cleared today's list. Choose one thing worth protecting next."
            first != null -> "$open active ${if (open == 1) "task" else "tasks"}. Begin with ${first.title}. One action at a time."
            else -> "Start small. Your next action is already on the list."
        }
    }

    fun evening(tasks: List<TaskEntity>): String {
        val completed = tasks.count { it.status == TaskStatus.COMPLETED }
        val skipped = tasks.count { it.status == TaskStatus.SKIPPED }
        val stillOpen = tasks.size - completed - skipped
        val base = when {
            tasks.isEmpty() -> "No tasks were scheduled today. Tomorrow is another chance to plan deliberately."
            completed == tasks.size -> "Every scheduled task is marked complete. Take a moment to recognise that effort."
            completed > 0 -> "$completed ${if (completed == 1) "task" else "tasks"} completed. Progress counts, even when the list is not finished."
            else -> "Today did not go to plan. That is information, not a verdict."
        }
        return "$base $skipped skipped · $stillOpen still open. Review, adjust, and begin again."
    }
}
