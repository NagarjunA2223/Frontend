package com.simats.physiotherapist.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    // Notification toggles
    private val _appointmentReminders = MutableStateFlow(prefs.getBoolean("appointment_reminders", true))
    val appointmentReminders: StateFlow<Boolean> = _appointmentReminders.asStateFlow()

    private val _massageTechniques = MutableStateFlow(prefs.getBoolean("massage_techniques", false))
    val massageTechniques: StateFlow<Boolean> = _massageTechniques.asStateFlow()

    private val _offersDiscounts = MutableStateFlow(prefs.getBoolean("offers_discounts", true))
    val offersDiscounts: StateFlow<Boolean> = _offersDiscounts.asStateFlow()

    // Preferences
    private val _appLanguage = MutableStateFlow(prefs.getString("app_language", "English") ?: "English")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    private val _appTheme = MutableStateFlow(prefs.getString("app_theme", "System Default") ?: "System Default")
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()

    fun updateAppointmentReminders(enabled: Boolean) {
        prefs.edit().putBoolean("appointment_reminders", enabled).apply()
        _appointmentReminders.value = enabled
    }

    fun updateMassageTechniques(enabled: Boolean) {
        prefs.edit().putBoolean("massage_techniques", enabled).apply()
        _massageTechniques.value = enabled
    }

    fun updateOffersDiscounts(enabled: Boolean) {
        prefs.edit().putBoolean("offers_discounts", enabled).apply()
        _offersDiscounts.value = enabled
    }

    fun updateAppLanguage(language: String) {
        prefs.edit().putString("app_language", language).apply()
        _appLanguage.value = language
    }

    fun updateAppTheme(theme: String) {
        prefs.edit().putString("app_theme", theme).apply()
        _appTheme.value = theme
    }

    // Auth
    private val _authToken = MutableStateFlow(prefs.getString("auth_token", null))
    val authToken: StateFlow<String?> = _authToken.asStateFlow()

    fun updateAuthToken(token: String?) {
        prefs.edit().putString("auth_token", token).apply()
        _authToken.value = token
    }

    fun savePassword(email: String, password: String) {
        prefs.edit().putString("saved_pass_$email", password).apply()
    }

    fun getPassword(email: String): String? {
        return prefs.getString("saved_pass_$email", null)
    }
}
