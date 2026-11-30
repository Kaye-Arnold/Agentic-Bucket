package dev.cadence.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE (scheduledTime >= :startMillis AND scheduledTime < :endMillis) OR (scheduledTime < :startMillis AND status IN ('PENDING','IN_PROGRESS','SNOOZED','RESCHEDULED')) ORDER BY scheduledTime ASC")
    fun observeForDay(startMillis: Long, endMillis: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY scheduledTime ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun getAlarmEligibleTasks(): List<TaskEntity>

    /** Compare-and-set prevents stale UI actions from bypassing the domain state machine. */
    @Query("UPDATE tasks SET status = :nextStatus, scheduledTime = :nextScheduledTime WHERE id = :id AND status = :expectedStatus")
    suspend fun transitionIfCurrent(
        id: String,
        expectedStatus: TaskStatus,
        nextStatus: TaskStatus,
        nextScheduledTime: Long
    ): Int

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}
