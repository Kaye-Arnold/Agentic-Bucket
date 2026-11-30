package dev.cadence.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.data.TaskRepository
import dev.cadence.app.data.TaskStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("cadence_settings", 0)
    private val repository = TaskRepository(application, AppDatabase.getInstance(application).taskDao())
    val tasks = repository.observeToday().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val spokenRemindersEnabled: Boolean
        get() = prefs.getBoolean("spoken_reminders_enabled", true)

    fun setSpokenRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("spoken_reminders_enabled", enabled).apply()
    }

    fun addTask(title: String) = viewModelScope.launch { runCatching { repository.add(title) } }
    fun transition(id: String, status: TaskStatus) = viewModelScope.launch { repository.transition(id, status) }
    fun rescheduleOneHour(id: String) = viewModelScope.launch { repository.rescheduleOneHour(id) }
    fun rescheduleTenMinutes(id: String) = viewModelScope.launch { repository.transition(id, TaskStatus.RESCHEDULED, System.currentTimeMillis() + 10 * 60_000L) }
    fun reopenTomorrow(id: String) = viewModelScope.launch { repository.reopenForTomorrow(id) }
}
