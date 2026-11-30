package dev.cadence.app.data

import androidx.room.TypeConverter

class TaskConverters {
    @TypeConverter fun fromStatus(value: TaskStatus): String = value.name
    @TypeConverter fun toStatus(value: String): TaskStatus = TaskStatus.valueOf(value)
}
