package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.remote.LoginRequest
import com.simats.physiotherapist.data.remote.SignupRequest
import com.simats.physiotherapist.data.remote.OtpRequest
import com.simats.physiotherapist.data.remote.ResetPasswordRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import org.json.JSONObject

import com.simats.physiotherapist.MyFirebaseMessagingService
import com.google.firebase.messaging.FirebaseMessaging
import com.simats.physiotherapist.data.local.SettingsManager

class AuthViewModel(
    private val repository: AppRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {
    val user = repository.user

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            repository.user.collect { user ->
                if (user != null) {
                    _userRole.value = user.role
                    _isLoggedIn.value = true
                    _token.value = settingsManager.authToken.value
                } else {
                    _isLoggedIn.value = false
                }
            }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _token = MutableStateFlow<String?>(settingsManager.authToken.value)
    val token: StateFlow<String?> = _token

    private val _registrationSuccess = MutableStateFlow(false)
    val registrationSuccess: StateFlow<Boolean> = _registrationSuccess

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole

    private val _currentEmail = MutableStateFlow("")
    val currentEmail: StateFlow<String> = _currentEmail

    private val _selectedRole = MutableStateFlow("patient") // default to patient
    val selectedRole: StateFlow<String> = _selectedRole


    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError

    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]{2,}$".toRegex()

    fun login(email: String, password: String) {
        _currentEmail.value = email
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = repository.login(email, password, _selectedRole.value)
                repository.saveUser(response.user) // Save user immediately
                repository.refreshProfile(response.token)
                _token.value = response.token
                settingsManager.updateAuthToken(response.token) // FIX: Persist token to avoid auth glitches on refresh
                _userRole.value = response.user.role // Set role BEFORE isLoggedIn to avoid navigation race
                _isLoggedIn.value = true
                
                // Register FCM token with backend
                registerFcmTokenWithBackend(response.token)
            } catch (e: Exception) {
                if (e is HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    val errorMsg = try {
                        JSONObject(errorBody ?: "").getString("error")
                    } catch (jsonException: Exception) {
                        if (e.code() == 404) "Server not found. Check Server IP (Ngrok URL) in settings ⚙️"
                        else if (e.code() == 502) "Bad Gateway. Is your Django server running?"
                        else "Server Error: ${e.code()}"
                    }
                    _error.value = errorMsg
                } else {
                    _error.value = "Network Error: Cannot connect to server. Check Server IP ⚙️"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Retrieve FCM token and register it with the backend.
     * Runs asynchronously — failures are non-critical and won't affect the user.
     */
    private fun registerFcmTokenWithBackend(authToken: String) {
        viewModelScope.launch {
            try {
                // Try stored token first (set by MyFirebaseMessagingService.onNewToken)
                val context = repository.settingsManager.context
                val storedToken = MyFirebaseMessagingService.getStoredToken(context)
                
                if (storedToken != null) {
                    repository.registerFcmToken(authToken, storedToken)
                } else {
                    // Fallback: request token from Firebase SDK
                    FirebaseMessaging.getInstance().token.addOnSuccessListener { fcmToken ->
                        viewModelScope.launch {
                            repository.registerFcmToken(authToken, fcmToken)
                            // Also store it locally for future use
                            context.getSharedPreferences("fcm_prefs", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putString("fcm_token", fcmToken)
                                .apply()
                        }
                    }.addOnFailureListener { e ->
                        println("DEBUG FCM: Failed to get FCM token: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                println("DEBUG FCM: registerFcmTokenWithBackend failed: ${e.message}")
            }
        }
    }

    fun signup(
        name: String, 
        email: String, 
        phone: String, 
        password: String, 
        role: String,
        specialty: String? = null,
        experience: Int? = null,
        price: Int? = null,
        city: String? = null,
        area: String? = null,
        hospital: String? = null
    ) {
        _currentEmail.value = email
        if (!validateSignup(name, email, phone, password)) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.signup(
                    SignupRequest(
                        name, email, phone, password, role,
                        specialty, experience, price, city, area, hospital
                    )
                )
                _registrationSuccess.value = true
            } catch (e: Exception) {
                if (e is HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    val errorMsg = try {
                        JSONObject(errorBody ?: "").getString("error")
                    } catch (jsonException: Exception) {
                        if (e.code() == 404) "Server not found. Check Server IP (Ngrok URL) in settings ⚙️"
                        else if (e.code() == 502) "Bad Gateway. Is your Django server running?"
                        else "Server Error: ${e.code()}"
                    }
                    _error.value = errorMsg
                } else {
                    _error.value = "Network Error: Cannot connect to server. Check Server IP ⚙️"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun validateSignup(name: String, email: String, phone: String, password: String): Boolean {
        var isValid = true
        
        if (name.length < 3) {
            _error.value = "Name must be at least 3 characters"
            isValid = false
        } else if (!email.matches(emailRegex)) {
            _emailError.value = "Invalid email format"
            isValid = false
        } else if (phone.length != 10) {
            _phoneError.value = "Phone must be 10 digits"
            isValid = false
        } else if (password.length < 8) {
            _passwordError.value = "Password must be at least 8 characters"
            isValid = false
        } else if (!password.any { it.isUpperCase() }) {
            _passwordError.value = "Password must contain an uppercase letter (A-Z)"
            isValid = false
        } else if (!password.any { it.isLowerCase() }) {
            _passwordError.value = "Password must contain a lowercase letter (a-z)"
            isValid = false
        } else if (!password.any { it.isDigit() }) {
            _passwordError.value = "Password must contain a number (0-9)"
            isValid = false
        } else if (!password.any { it in setOf('!','@','#','$','%','^','&','*','(',')','-','_','+','=','[',']','{','}','|',';',':',',','.','<','>','/','?') }) {
            _passwordError.value = "Password must contain a special character (!@#\$%^&*)"
            isValid = false
        }

        return isValid
    }

    fun validateEmail(email: String) {
        _emailError.value = if (email.isNotEmpty() && !email.matches(emailRegex)) "Invalid email format" else null
    }

    fun clearValidationErrors() {
        _emailError.value = null
        _phoneError.value = null
        _passwordError.value = null
        _error.value = null
    }

    fun forgotPassword(email: String, onSuccess: () -> Unit) {
        _currentEmail.value = email
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.sendResetOtp(email)
                onSuccess()
            } catch (e: Exception) {
                if (e.message?.contains("404") == true) {
                    _error.value = "Account does not exist with this email address."
                } else {
                    _error.value = e.message ?: "Failed to send reset code"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.resetPassword(email, newPassword)
                repository.savePassword(email, newPassword)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Reset request failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyResetOtp(email: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.verifyResetOtp(email, otp)
                onSuccess()
            } catch (e: Exception) {
                _error.value = if (e is HttpException) {
                    try {
                        val errorBody = e.response()?.errorBody()?.string()
                        JSONObject(errorBody ?: "").getString("error")
                    } catch (jsonEx: Exception) {
                        e.message ?: "Invalid OTP"
                    }
                } else {
                    e.message ?: "Invalid OTP"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = repository.verifyOtp(email, otp)
                repository.saveUser(response.user) // Save user immediately
                _userRole.value = response.user.role
                _token.value = response.token
                settingsManager.updateAuthToken(response.token)
                _isLoggedIn.value = true
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Verification failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetRegistrationStatus() {
        _registrationSuccess.value = false
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            settingsManager.updateAuthToken(null)
            _token.value = null
            _userRole.value = "patient"
            _isLoggedIn.value = false
            _selectedRole.value = "patient" // reset to default
        }
    }

    fun setSelectedRole(role: String) {
        _selectedRole.value = role
    }

    fun getSavedPassword(email: String): String? {
        return repository.getPassword(email)
    }
}
