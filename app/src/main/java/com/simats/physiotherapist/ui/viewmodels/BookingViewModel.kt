package com.simats.physiotherapist.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.remote.CreateBookingRequest
import com.simats.physiotherapist.data.models.TherapistEntity
import com.simats.physiotherapist.data.models.AvailabilityEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookingViewModel(private val repository: AppRepository) : ViewModel() {

    private val _selectedTherapist = MutableStateFlow<TherapistEntity?>(null)
    val selectedTherapist: StateFlow<TherapistEntity?> = _selectedTherapist

    val bookings = repository.bookings

    private val _bookingSuccess = MutableStateFlow(false)
    val bookingSuccess: StateFlow<Boolean> = _bookingSuccess

    private val _isBooking = MutableStateFlow(false)
    val isBooking: StateFlow<Boolean> = _isBooking

    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate

    private val _selectedDateISO = MutableStateFlow("")
    val selectedDateISO: StateFlow<String> = _selectedDateISO

    private val _selectedTime = MutableStateFlow("")
    val selectedTime: StateFlow<String> = _selectedTime

    private val _selectedTime24h = MutableStateFlow("")
    val selectedTime24h: StateFlow<String> = _selectedTime24h

    private val _treatmentDetails = MutableStateFlow("")
    val treatmentDetails: StateFlow<String> = _treatmentDetails

    private val _selectedAddress = MutableStateFlow("")
    val selectedAddress: StateFlow<String> = _selectedAddress

    private val _selectedLatLng = MutableStateFlow<Pair<Double, Double>?>(null)
    val selectedLatLng: StateFlow<Pair<Double, Double>?> = _selectedLatLng

    // Razorpay State
    private val _razorpayOrderId = MutableStateFlow<String?>(null)
    val razorpayOrderId: StateFlow<String?> = _razorpayOrderId

    private val _paymentStatus = MutableStateFlow<String?>(null)
    val paymentStatus: StateFlow<String?> = _paymentStatus

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Availability
    private val _selectedTherapistId = MutableStateFlow<String?>(null)

    val therapistAvailability: StateFlow<List<AvailabilityEntity>> = _selectedTherapistId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getAvailabilityFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDayOfWeek = MutableStateFlow(-1)

    val availableSlots: StateFlow<List<Pair<String, String>>> = combine(therapistAvailability, _selectedDayOfWeek) { avail, dayIdx ->
        if (dayIdx == -1 || avail.isEmpty()) return@combine emptyList<Pair<String, String>>()
        
        val dayAvail = avail.find { it.dayOfWeek == dayIdx && it.isAvailable }
        if (dayAvail == null) return@combine emptyList<Pair<String, String>>()

        val slots = mutableListOf<Pair<String, String>>()
        try {
            // Robust parsing for "HH:mm" or "HH:mm:ss"
            val startHour = dayAvail.startTime.split(":").firstOrNull()?.toIntOrNull() ?: 9
            val endHour = dayAvail.endTime.split(":").firstOrNull()?.toIntOrNull() ?: 17
            
            for (hour in startHour until endHour) {
                val displayTime = if (hour < 12) {
                    "${if (hour == 0) 12 else hour}:00 AM"
                } else {
                    "${if (hour == 12) 12 else hour - 12}:00 PM"
                }
                val time24h = String.format("%02d:00", hour)
                slots.add(displayTime to time24h)
            }
        } catch (e: Exception) {
            // Fallback slots if parsing bizarrely fails
            slots.addAll(listOf("09:00 AM" to "09:00", "11:00 AM" to "11:00", "02:00 PM" to "14:00"))
        }
        slots
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Polling for patient-side booking status updates
    private var pollingJob: Job? = null

    private val _bookingStatusChanged = MutableStateFlow(false)
    val bookingStatusChanged: StateFlow<Boolean> = _bookingStatusChanged

    val enrouteBooking = bookings.map { list ->
        list.find { it.status == "ON_THE_WAY" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val therapistLocation = enrouteBooking.map { booking ->
        if (booking != null) Pair(booking.therapistLatitude, booking.therapistLongitude) else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectTherapist(therapist: TherapistEntity) {
        _selectedTherapist.value = therapist
        _selectedTherapistId.value = therapist.id
        
        // Reset previous selections
        _selectedDate.value = ""
        _selectedDateISO.value = ""
        _selectedDayOfWeek.value = -1
        _selectedTime.value = ""
        _selectedTime24h.value = ""
        _treatmentDetails.value = ""
        
        // Fetch fresh availability from server
        viewModelScope.launch {
            try {
                repository.refreshAvailability(therapist.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    init {
        // Init block no longer needs to manually launch combine flows
        // as they are established as StateFlows above.
    }

    fun setDate(displayDate: String, isoDate: String, dayOfWeek: Int) {
        _selectedDate.value = displayDate
        _selectedDateISO.value = isoDate
        _selectedDayOfWeek.value = dayOfWeek
    }

    private fun generateSlotsForDay(dayOfWeek: Int) {
        _selectedDayOfWeek.value = dayOfWeek
    }

    fun setTime(displayTime: String, time24h: String) {
        _selectedTime.value = displayTime
        _selectedTime24h.value = time24h
    }

    fun updateDetails(details: String) {
        _treatmentDetails.value = details
    }

    fun setLocation(address: String, lat: Double, lng: Double) {
        _selectedAddress.value = address
        _selectedLatLng.value = Pair(lat, lng)
    }

    fun confirmBooking(token: String, paymentId: String? = null, signature: String? = null) {
        val therapist = _selectedTherapist.value ?: return
        _isBooking.value = true
        viewModelScope.launch {
            try {
                Log.d("BOOKING", "Creating booking for therapist: ${therapist.id}")
                repository.createBooking(
                    token,
                    CreateBookingRequest(
                        therapistId = therapist.id,
                        date = _selectedDateISO.value,
                        time = _selectedTime24h.value,
                        treatment = _treatmentDetails.value,
                        notes = "",
                        address = _selectedAddress.value,
                        latitude = _selectedLatLng.value?.first ?: 0.0,
                        longitude = _selectedLatLng.value?.second ?: 0.0
                    )
                )
                
                // If we have payment details, verify it
                if (paymentId != null && _razorpayOrderId.value != null && signature != null) {
                    Log.d("BOOKING", "Verifying payment: $paymentId")
                    repository.verifyPayment(token, _razorpayOrderId.value!!, paymentId, signature)
                }

                _errorMessage.value = null
                _bookingSuccess.value = true
                Log.d("BOOKING", "Booking successful!")
                // Start polling for status updates after booking
                startPolling(token)
            } catch (e: Exception) {
                Log.e("BOOKING", "Booking failed!", e)
                _bookingSuccess.value = false
                
                // Try to extract HTTP error message from Retrofit exception
                val errorBody = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
                Log.e("BOOKING", "Retrofit HttpException body: $errorBody")
                
                when {
                    !errorBody.isNullOrBlank() -> _errorMessage.value = errorBody
                    e is java.net.SocketTimeoutException -> _errorMessage.value = "Request timed out. Please check your connection and try again."
                    e is java.io.IOException -> _errorMessage.value = "Network error. Please check your internet connection."
                    else -> _errorMessage.value = e.message ?: "Something went wrong. Please try again."
                }
            } finally {
                _isBooking.value = false
            }
        }
    }

    fun startPaymentFlow(token: String, amount: Int) {
        viewModelScope.launch {
            try {
                val order = repository.createRazorpayOrder(token, amount)
                _razorpayOrderId.value = order.id
            } catch (e: Exception) {
                _paymentStatus.value = "Order creation failed"
            }
        }
    }

    fun clearRazorpayData() {
        _razorpayOrderId.value = null
        _paymentStatus.value = null
    }
    
    fun resetBookingStatus() {
        _bookingSuccess.value = false
        _errorMessage.value = null
    }

    // ====== Real-time Polling for booking status ======

    fun startPolling(token: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(15_000) // Poll every 15 seconds
                try {
                    repository.refreshBookings(token)
                } catch (_: Exception) { }
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun startLiveTrackingPolling(token: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                try {
                    repository.refreshBookings(token)
                } catch (_: Exception) { }
                delay(10_000) // Poll every 10 seconds during live tracking
            }
        }
    }

    fun clearStatusChanged() {
        _bookingStatusChanged.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}

