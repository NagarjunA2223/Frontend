package com.simats.physiotherapist.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.physiotherapist.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SupportViewModel(private val repository: AppRepository) : ViewModel() {

    val tickets = repository.supportTickets
    

    private val _faqs = MutableStateFlow<List<com.simats.physiotherapist.data.remote.FaqResponse>>(emptyList())
    val faqs: StateFlow<List<com.simats.physiotherapist.data.remote.FaqResponse>> = _faqs.asStateFlow()

    fun refreshFaqs() {
        viewModelScope.launch {
            _faqs.value = repository.getFaqs()
        }
    }

    fun createTicket(token: String, subject: String, description: String) {
        viewModelScope.launch {
            repository.createSupportTicket(token, subject, description)
        }
    }

    fun refreshTickets(token: String, userId: String) {
        viewModelScope.launch {
            repository.refreshSupportTickets(token, userId)
        }
    }
}
