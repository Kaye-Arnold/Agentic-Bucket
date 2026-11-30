package dev.cadence.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    /** Absolute epoch milliseconds; the UI renders it in the device's current zone. */
    val scheduledTime: Long,
    val status: TaskStatus = TaskStatus.PENDING,
    val category: String = "Personal",
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED, SNOOZED, RESCHEDULED, SKIPPED
}
