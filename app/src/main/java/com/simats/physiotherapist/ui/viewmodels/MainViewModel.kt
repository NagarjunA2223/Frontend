package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.models.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // User State
    val userState: StateFlow<UserEntity?> = repository.user
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Therapist Discovery State
    private val _isLocationSelected = MutableStateFlow(false)
    val isLocationSelected: StateFlow<Boolean> = _isLocationSelected.asStateFlow()

    val therapists: StateFlow<List<TherapistEntity>> = repository.therapists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectLocation(address: String) {
        _isLocationSelected.value = true
        // In a real app, refresh therapists based on lat/lng of address
        viewModelScope.launch {
            repository.refreshTherapists() // Load all therapists on launch
        }
    }

    // Booking State
    val bookings: StateFlow<List<BookingEntity>> = repository.bookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cancelBooking(token: String, bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(token, bookingId)
        }
    }
    
    fun submitReview(token: String, userId: String, therapistId: String, bookingId: String, rating: Int, comment: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.submitReview(token, userId, therapistId, bookingId, rating, comment)
            if (success) onSuccess()
        }
    }

    // Auth logic
    fun login(email: String, otp: String) {
        // Implement API login and insert to local DB
    }
}
