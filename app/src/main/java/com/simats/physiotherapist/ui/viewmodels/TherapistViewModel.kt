package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.remote.SetAvailabilityRequest
import com.simats.physiotherapist.data.models.AvailabilityEntity
import com.simats.physiotherapist.data.models.TherapistEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

class TherapistViewModel(private val repository: AppRepository) : ViewModel() {

    val settingsManager = repository.settingsManager

    val bookings = repository.bookings
    val earnings = repository.earnings
    val payouts = repository.payouts
    val notifications = repository.notifications
    val recentNotifications = notifications.map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingBookings = bookings.map { list ->
        list.filter { it.status.uppercase() == "PENDING" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedScheduledDate = MutableStateFlow(java.time.LocalDate.now().toString())
    val selectedScheduledDate: StateFlow<String> = _selectedScheduledDate

    val acceptedBookings = combine(bookings, _selectedScheduledDate) { list, selectedDate ->
        list.filter { 
            (it.status == "ACCEPTED" || it.status == "APPROVED" || it.status == "CONFIRMED" || it.status == "UPCOMING") && 
            it.date == selectedDate 
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allScheduledBookings = bookings.map { list ->
        list.filter { 
            (it.status == "ACCEPTED" || it.status == "APPROVED" || it.status == "CONFIRMED" || it.status == "UPCOMING")
        }.sortedBy { it.date + it.time }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inProgressBookings = bookings.map { list ->
        list.filter { it.status == "IN_PROGRESS" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enrouteBookings = bookings.map { list ->
        list.filter { it.status == "ON_THE_WAY" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedBookings = bookings.map { list ->
        list.filter { it.status == "COMPLETED" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalBalance = combine(earnings, payouts) { earnList, payoutList ->
        val totalEarned = earnList.sumOf { it.amount }
        val totalPaidOut = payoutList.filter { it.status != "REJECTED" }.sumOf { it.amount }
        totalEarned - totalPaidOut
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentTherapist = combine(repository.therapists, repository.user) { therapists, user ->
        if (user != null) {
            val userIdInt = user.id.toIntOrNull()
            // IMPORTANT: Only match by registrationId (the FK to Registration table).
            // Do NOT use `it.id == user.id` — Therapist.id and Registration.id are
            // independent sequences and comparing them causes wrong-profile clashes.
            therapists.find { it.registrationId == userIdInt }
        } else {
            null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _averageRating = MutableStateFlow(4.9f)
    val averageRating: StateFlow<Float> = _averageRating

    // Availability
    private val _availability = MutableStateFlow<List<AvailabilityEntity>>(emptyList())
    val availability: StateFlow<List<AvailabilityEntity>> = _availability

    private val _availabilitySaved = MutableStateFlow(false)
    val availabilitySaved: StateFlow<Boolean> = _availabilitySaved

    // Polling & Tracking
    private var pollingJob: Job? = null
    private var locationSharingJob: Job? = null

    private val _hasNewRequests = MutableStateFlow(false)
    val hasNewRequests: StateFlow<Boolean> = _hasNewRequests

    fun setSelectedDate(date: String) {
        _selectedScheduledDate.value = date
    }

    fun refreshDashboard(token: String, therapistId: String, userId: String) {
        viewModelScope.launch {
            // Use token-authenticated endpoint to fetch ONLY this therapist's own profile.
            // This replaces the old refreshTherapists() call which loaded ALL therapists into
            // the local DB, causing currentTherapist to potentially match the wrong profile.
            repository.refreshMyTherapistProfile(token)

            repository.refreshEarnings(token, therapistId)
            repository.refreshTherapistBookings(token, therapistId, userId)
            repository.refreshPayouts(token, therapistId)
            repository.refreshNotifications(token, userId)
            repository.refreshAvailability(therapistId)
            
            // Fetch reviews to calculate rating
            try {
                val reviews = repository.getReviews(token, therapistId)
                if (reviews.isNotEmpty()) {
                    val avg = reviews.map { it.rating }.average()
                    _averageRating.value = avg.toFloat()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadMyProfile(token: String) {
        viewModelScope.launch {
            try {
                repository.refreshMyTherapistProfile(token)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun refreshTherapists(token: String, therapistId: String) {
        viewModelScope.launch {
            try {
                repository.refreshSpecificTherapist(therapistId)
            } catch (e: Exception) {
                // Silent fail — currentTherapist will just stay null
                e.printStackTrace()
            }
        }
    }

    fun loadAllTherapists() {
        viewModelScope.launch {
            try {
                android.util.Log.d("SET_AVAIL", "Loading all therapists from API...")
                repository.refreshTherapists()
                android.util.Log.d("SET_AVAIL", "Therapist list refreshed successfully.")
            } catch (e: Exception) {
                android.util.Log.e("SET_AVAIL", "Failed to load therapists: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun acceptBooking(token: String, bookingId: String) {
        viewModelScope.launch {
            repository.acceptBooking(token, bookingId)
            val therapistId = currentTherapist.value?.id ?: ""
            repository.refreshTherapistBookings(token, therapistId, "")
        }
    }

    fun rejectBooking(token: String, bookingId: String, reason: String = "") {
        viewModelScope.launch {
            repository.rejectBooking(token, bookingId, reason)
            val therapistId = currentTherapist.value?.id ?: ""
            repository.refreshTherapistBookings(token, therapistId, "")
        }
    }

    fun cancelBooking(token: String, bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(token, bookingId)
            val therapistId = currentTherapist.value?.id ?: ""
            repository.refreshTherapistBookings(token, therapistId, "")
        }
    }

    fun completeBooking(token: String, bookingId: String) {
        viewModelScope.launch {
            repository.completeBooking(token, bookingId)
            val therapistId = currentTherapist.value?.id ?: ""
            repository.refreshTherapistBookings(token, therapistId, "")
            repository.refreshEarnings(token, therapistId)
            stopLocationSharing()
        }
    }

    fun setEnroute(token: String, bookingId: String) {
        viewModelScope.launch {
            repository.setEnroute(token, bookingId)
            startLocationSharing(token, bookingId)
        }
    }

    fun markNotificationAsRead(token: String, notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(token, notificationId)
        }
    }

    fun startTreatment(token: String, bookingId: String, otp: String = "", onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.startTreatment(token, bookingId, otp)
                stopLocationSharing()
                onSuccess()
            } catch (e: Exception) {
                val errorMsg = e.message ?: ""
                val msg = when {
                    errorMsg.contains("401") -> "Unauthorized access. Please login again."
                    errorMsg.contains("403") -> "Authentication failed. Please login again."
                    errorMsg.contains("400") -> "Treatment cannot start for this booking status."
                    else -> if (errorMsg.isNotBlank()) errorMsg else "Connection error"
                }
                onError(msg)
            }
        }
    }

    fun saveProfile(token: String, therapistId: String, license: String, specialization: String, experience: String, city: String, area: String, hospital: String) {
        viewModelScope.launch {
            val fields = mapOf(
                "specialty" to specialization,
                "experience" to experience,
                "city" to city,
                "area" to area,
                "hospital" to hospital,
                "bio" to "Practicing at $hospital, $area", // Default bio
                "services" to specialization // Default services
            )
            repository.updateTherapistProfile(token, therapistId, fields)
        }
    }

    fun requestWithdrawal(token: String, amount: Int, bankDetails: String, onComplete: (Boolean, String) -> Unit) {
        val therapistId = currentTherapist.value?.id ?: ""
        if (therapistId.isBlank()) {
            onComplete(false, "Therapist profile not found")
            return
        }
        
        viewModelScope.launch {
            try {
                repository.requestPayout(token, therapistId, amount, bankDetails)
                repository.refreshPayouts(token, therapistId)
                repository.refreshEarnings(token, therapistId) // Refresh earnings too just in case
                onComplete(true, "Withdrawal request submitted!")

            } catch (e: Exception) {
                onComplete(false, e.message ?: "Failed to submit request")
            }
        }
    }

    fun savePayoutMethod(token: String, therapistId: String, accountName: String, accountNumber: String, ifsc: String) {
        viewModelScope.launch {
            val bankDetails = "Account: $accountName, No: $accountNumber, IFSC: $ifsc"
            val fields = mapOf("bank_details" to bankDetails)
            repository.updateTherapistProfile(token, therapistId, fields)
        }
    }

    // ====== Availability Management ======
    private var availabilityJob: Job? = null

    fun refreshAvailability(therapistId: String) {
        availabilityJob?.cancel()
        availabilityJob = viewModelScope.launch {
            repository.refreshAvailability(therapistId)
            repository.getAvailabilityFlow(therapistId)
                .onEach { _availability.value = it }
                .launchIn(this)
        }
    }

    fun saveAllAvailability(token: String, therapistId: String, slots: List<SetAvailabilityRequest>) {
        viewModelScope.launch {
            try {
                repository.bulkSetAvailability(token, therapistId, slots)
                _availabilitySaved.value = true
            } catch (e: Exception) {
                e.printStackTrace()
                _availabilitySaved.value = false
            }
        }
    }

    fun saveAvailability(token: String, therapistId: String, dayOfWeek: Int, startTime: String, endTime: String, isAvailable: Boolean) {
        viewModelScope.launch {
            try {
                repository.setAvailability(
                    token,
                    therapistId,
                    SetAvailabilityRequest(
                        dayOfWeek = dayOfWeek,
                        startTime = startTime,
                        endTime = endTime,
                        isAvailable = isAvailable
                    )
                )
                _availabilitySaved.value = true
            } catch (e: Exception) {
                _availabilitySaved.value = false
            }
        }
    }

    fun resetAvailabilitySaved() {
        _availabilitySaved.value = false
    }

    // ====== Real-time Polling ======

    fun startPolling(token: String, therapistId: String, userId: String) {
        pollingJob?.cancel()
        println("DEBUG: startPolling called for therapistId: $therapistId, userId: $userId")
        pollingJob = viewModelScope.launch {
            println("DEBUG: Starting therapist polling for ID: $therapistId, UserID: $userId")
            while (true) {
                try {
                    val previousPendingCount = pendingBookings.value.size
                    
                    // Refresh both bookings and notifications
                    println("DEBUG: Polling - Refreshing bookings (ID: $therapistId) and notifications (UID: $userId)...")
                    repository.refreshTherapistBookings(token, therapistId, userId)
                    repository.refreshNotifications(token, userId)
                    repository.refreshEarnings(token, therapistId)
                    println("DEBUG: Polling - Refresh successful.")
                    
                    // Check if new pending bookings appeared for the badge
                    delay(500) // Brief delay for flow to update
                    val newPendingCount = pendingBookings.value.size
                    if (newPendingCount > previousPendingCount) {
                        _hasNewRequests.value = true
                    }
                } catch (e: Exception) { 
                    println("DEBUG: Polling failed: ${e.message}")
                    e.printStackTrace()
                }
                delay(8_000) // Poll every 8 seconds for faster updates
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun clearNewRequests() {
        _hasNewRequests.value = false
    }

    // ====== Live Tracking Sharing ======

    private fun startLocationSharing(token: String, bookingId: String) {
        locationSharingJob?.cancel()
        locationSharingJob = viewModelScope.launch {
            // Simulated movement for demo purposes
            var currentLat = 12.9716
            var currentLng = 77.5946
            
            while (true) {
                repository.updateTherapistLocation(token, bookingId, currentLat, currentLng)
                delay(10_000) // Update location every 10 seconds
                
                // Slightly update simulated location
                currentLat += (Math.random() - 0.5) * 0.001
                currentLng += (Math.random() - 0.5) * 0.001
            }
        }
    }

    private fun stopLocationSharing() {
        locationSharingJob?.cancel()
        locationSharingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
        stopLocationSharing()
    }
}
