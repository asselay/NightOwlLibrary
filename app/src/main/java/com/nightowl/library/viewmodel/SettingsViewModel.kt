package com.nightowl.library.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nightowl.library.data.model.ReservationSort
import com.nightowl.library.data.model.ThemeMode
import com.nightowl.library.data.model.UserPreferences
import com.nightowl.library.data.preferences.UserPreferencesRepository
import com.nightowl.library.data.repository.ReservationRepository
import com.nightowl.library.nightOwlApplication
import com.nightowl.library.work.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: UserPreferencesRepository,
    private val reservationRepository: ReservationRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences()
        )

    val scheduledReminders: StateFlow<Int> = reminderScheduler.scheduledReminderCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun onReservationSortChange(sort: ReservationSort) {
        viewModelScope.launch {
            repository.setReservationSort(sort)
        }
    }

    fun onRemindersChange(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRemindersEnabled(enabled)
            if (enabled) {
                reminderScheduler.scheduleAll(reservationRepository.observeReservations().first())
            } else {
                reminderScheduler.cancelAllReservationReminders()
            }
        }
    }

    fun sendTestReminder() {
        reminderScheduler.sendTestReminder()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = nightOwlApplication().container
                SettingsViewModel(
                    repository = container.userPreferencesRepository,
                    reservationRepository = container.reservationRepository,
                    reminderScheduler = container.reminderScheduler
                )
            }
        }
    }
}