package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.models.TherapistEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class PatientViewModel(private val repository: AppRepository) : ViewModel() {

    val user = repository.user
    val therapists = repository.therapists
    val addresses = repository.addresses
    val notifications = repository.notifications
    val bookings = repository.bookings
    val healthRecords = repository.healthRecords
    val healthMetrics = repository.healthMetrics

    // Preferences
    val appointmentReminders = repository.settingsManager.appointmentReminders
    val massageTechniques = repository.settingsManager.massageTechniques
    val offersDiscounts = repository.settingsManager.offersDiscounts
    val appLanguage = repository.settingsManager.appLanguage
    val appTheme = repository.settingsManager.appTheme

    fun updateAppointmentReminders(enabled: Boolean) = repository.settingsManager.updateAppointmentReminders(enabled)
    fun updateMassageTechniques(enabled: Boolean) = repository.settingsManager.updateMassageTechniques(enabled)
    fun updateOffersDiscounts(enabled: Boolean) = repository.settingsManager.updateOffersDiscounts(enabled)
    fun updateAppLanguage(lang: String) = repository.settingsManager.updateAppLanguage(lang)
    fun updateAppTheme(theme: String) = repository.settingsManager.updateAppTheme(theme)

    fun saveAddress(token: String, address: com.simats.physiotherapist.data.models.AddressEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.saveAddress(token, address)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val _currentLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val currentLocation: StateFlow<Pair<Double, Double>?> = _currentLocation

    private val _aiMessages = MutableStateFlow<List<com.simats.physiotherapist.data.models.ChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<com.simats.physiotherapist.data.models.ChatMessage>> = _aiMessages

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading

    fun updateCurrentLocation(lat: Double, lng: Double) {
        _currentLocation.value = Pair(lat, lng)
    }

    fun refreshAddresses(token: String, userId: String) {
        viewModelScope.launch {
            repository.refreshAddresses(token, userId)
        }
    }
    
    fun refreshNotifications(token: String, userId: String) {
        viewModelScope.launch {
            repository.refreshNotifications(token, userId)
        }
    }

    fun markNotificationAsRead(token: String, notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(token, notificationId)
        }
    }
    
    fun refreshBookings(token: String, userId: String) {
        viewModelScope.launch {
            repository.refreshPatientBookings(token, userId)
        }
    }
    private val _allLocations = MutableStateFlow<List<com.simats.physiotherapist.data.remote.LocationEntity>>(emptyList())
    val allLocations: StateFlow<List<com.simats.physiotherapist.data.remote.LocationEntity>> = _allLocations

    private val _locationSearchQuery = MutableStateFlow("")
    val locationSearchQuery: StateFlow<String> = _locationSearchQuery

    val filteredLocations = combine(_allLocations, _locationSearchQuery) { list, query ->
        if (query.isEmpty()) list
        else list.filter { 
            it.area.contains(query, ignoreCase = true) || 
            it.city.contains(query, ignoreCase = true) ||
            it.state.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedLocation = MutableStateFlow("Current Location")
    val selectedLocation: StateFlow<String> = _selectedLocation

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredTherapists = combine(therapists, _searchQuery, _selectedLocation) { list, query, location ->
        val filteredByQuery = if (query.isEmpty()) list
        else list.filter { 
            it.name.contains(query, ignoreCase = true) || 
            it.specialty.contains(query, ignoreCase = true) ||
            it.city.contains(query, ignoreCase = true) ||
            it.area.contains(query, ignoreCase = true) ||
            it.hospital.contains(query, ignoreCase = true)
        }

        if (location == "Current Location" || location.isBlank()) {
            filteredByQuery
        } else {
            val parts = location.split(",")
            val selectedArea = if (parts.size > 1) parts[0].trim() else ""
            val selectedCity = if (parts.size > 1) parts[1].trim() else location.trim()
            
            // Loosened Filtering: Get all in city, sort by area match
            val filteredByCity = filteredByQuery.filter { it.city.contains(selectedCity, ignoreCase = true) }
            
            val userLoc = _currentLocation.value
            filteredByCity.sortedWith(
                compareByDescending<TherapistEntity> { 
                    selectedArea.isNotEmpty() && it.area.contains(selectedArea, ignoreCase = true)
                }.thenBy { 
                    if (userLoc != null) calculateDistance(userLoc.first, userLoc.second, it.latitude, it.longitude) else 0.0
                }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Radius of the earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
                kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
                kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return r * c
    }

    fun getClosestLocation(lat: Double, lng: Double): com.simats.physiotherapist.data.remote.LocationEntity? {
        val locs = _allLocations.value
        if (locs.isEmpty()) return null
        return locs.minByOrNull { calculateDistance(lat, lng, it.latitude, it.longitude) }
    }

    val bookingCount = bookings.map { it.size }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val reportCount = healthRecords.map { it.size }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val healthScore = healthMetrics.map { metrics ->
        if (metrics.isEmpty()) 98 // Fallback or fixed starting point
        else {
            // Simple logic: higher mobility and lower pain increases score
            val mobility = metrics.find { it.type == "MOBILITY" }?.value?.toIntOrNull() ?: 70
            val pain = metrics.find { it.type == "PAIN_LEVEL" }?.value?.toIntOrNull() ?: 5
            
            // Score = Mobility% - (Pain * 2) + offset
            (mobility - (pain * 2) + 20).coerceIn(0..100)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 98)

    fun refreshProfileData(token: String) {
        viewModelScope.launch {
            repository.refreshProfile(token)
            val currentUser = user.first()
            currentUser?.let {
                repository.refreshHealthData(token, it.id)
                repository.refreshNotifications(token, it.id)
                repository.refreshAddresses(token, it.id)
                repository.refreshPatientBookings(token, it.id)
                repository.refreshSupportTickets(token, it.id)
            }
        }
    }

    fun refreshTherapists(city: String = "", area: String = "", search: String = "") {
        viewModelScope.launch {
            repository.refreshTherapists(city, area, search)
        }
    }

    fun updateLocation(location: String) {
        if (location.isBlank()) {
            refreshTherapists() // Fetch all if nothing selected
            return
        }
        _selectedLocation.value = location
        // Extract city from location string like "Area, City"
        val parts = location.split(",")
        val city = if (parts.size > 1) parts[1].trim() else location.trim()
        refreshTherapists(city = city)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun fetchLocations() {
        viewModelScope.launch {
            try {
                val locs = repository.getLocations()
                _allLocations.value = locs
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateLocationSearchQuery(query: String) {
        _locationSearchQuery.value = query
    }

    private val _updateStatus = MutableStateFlow<Boolean?>(null) // true = success, false = failure, null = idle
    val updateStatus: StateFlow<Boolean?> = _updateStatus

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchProfile(token: String) {
        viewModelScope.launch {
            repository.refreshProfile(token)
        }
    }

    fun updateProfile(token: String, user: com.simats.physiotherapist.data.models.UserEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.updateProfile(token, user)
                _updateStatus.value = true
                onSuccess()
            } catch (e: Exception) {
                _updateStatus.value = false
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetUpdateStatus() {
        _updateStatus.value = null
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onSuccess()
        }
    }

    fun deleteAccount(token: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteAccount(token)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun clearAppData(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.clearAllData()
            onSuccess()
        }
    }

    fun cancelBooking(token: String, bookingId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.cancelBooking(token, bookingId)
                val userId = user.first()?.id ?: ""
                repository.refreshPatientBookings(token, userId)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ====== Real-time Polling ======
    private var pollingJob: Job? = null

    fun startPolling(token: String, userId: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                try {
                    repository.refreshPatientBookings(token, userId)
                    repository.refreshNotifications(token, userId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(8_000) // Poll every 8 seconds
            }
        }
    }

    fun sendAiAssistantMessage(text: String, location: String? = null) {
        if (text.isBlank()) return
        
        val userMsg = com.simats.physiotherapist.data.models.ChatMessage(text, false)
        _aiMessages.value = _aiMessages.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            val response = repository.sendAiMessage(text, location)
            val botMsg = com.simats.physiotherapist.data.models.ChatMessage(response, true)
            _aiMessages.value = _aiMessages.value + botMsg
            _isAiLoading.value = false
        }
    }

    fun addInitialAiGreeting(userName: String) {
        if (_aiMessages.value.isEmpty()) {
            _aiMessages.value = listOf(
                com.simats.physiotherapist.data.models.ChatMessage(
                    "Hello $userName! I'm your Physio AI Assistant. How can I help you with your recovery today?",
                    true
                )
            )
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
