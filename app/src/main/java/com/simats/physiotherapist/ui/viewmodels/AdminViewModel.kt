package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.remote.PlatformStatsResponse
import com.simats.physiotherapist.data.models.BookingEntity
import com.simats.physiotherapist.data.models.TherapistEntity
import com.simats.physiotherapist.data.models.SystemSettingEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AppRepository) : ViewModel() {

    private val _stats = MutableStateFlow<PlatformStatsResponse?>(null)
    val stats: StateFlow<PlatformStatsResponse?> = _stats.asStateFlow()

    private val _bookings = MutableStateFlow<List<BookingEntity>>(emptyList())
    val bookings: StateFlow<List<BookingEntity>> = _bookings.asStateFlow()

    private val _systemSettings = MutableStateFlow<List<SystemSettingEntity>>(emptyList())
    val systemSettings: StateFlow<List<SystemSettingEntity>> = _systemSettings.asStateFlow()

    val therapists: StateFlow<List<TherapistEntity>> = repository.therapists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun refreshData(token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _stats.value = repository.getPlatformStats(token)
                _bookings.value = repository.getAdminBookings(token)
                _systemSettings.value = repository.getSystemSettings(token)
                repository.refreshTherapists()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyTherapist(token: String, therapistId: String, isVerified: Boolean) {
        viewModelScope.launch {
            repository.verifyTherapist(token, therapistId, isVerified)
        }
    }

    fun updateSetting(token: String, setting: SystemSettingEntity) {
        viewModelScope.launch {
            repository.updateSystemSetting(token, setting)
            _systemSettings.value = repository.getSystemSettings(token)
        }
    }

    fun broadcast(token: String, title: String, message: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.broadcastNotification(token, title, message)
                onComplete(true, "Broadcast sent successfully!")
            } catch (e: Exception) {
                onComplete(false, e.message ?: "Failed to send broadcast")
            }
        }
    }
}
