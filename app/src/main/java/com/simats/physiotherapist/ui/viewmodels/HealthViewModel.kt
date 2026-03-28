package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HealthViewModel(private val repository: AppRepository) : ViewModel() {

    val healthMetrics = repository.healthMetrics
    val healthRecords = repository.healthRecords

    fun refreshHealthData(token: String, userId: String) {
        viewModelScope.launch {
            repository.refreshHealthData(token, userId)
        }
    }

    fun uploadRecord(token: String, title: String, filePart: okhttp3.MultipartBody.Part) {
        viewModelScope.launch {
            try {
                repository.uploadReport(token, title, filePart)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
