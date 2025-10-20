package com.statusviewer.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.statusviewer.app.data.model.Status
import com.statusviewer.app.data.repository.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatusViewModel : ViewModel() {
    
    private val repository = StatusRepository()
    
    private val _statuses = MutableStateFlow<List<Status>>(emptyList())
    val statuses: StateFlow<List<Status>> = _statuses.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _selectedStatus = MutableStateFlow<Status?>(null)
    val selectedStatus: StateFlow<Status?> = _selectedStatus.asStateFlow()
    
    fun loadStatuses() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getStatuses().collect { statusList ->
                _statuses.value = statusList
                _isLoading.value = false
            }
        }
    }
    
    fun selectStatus(status: Status) {
        _selectedStatus.value = status
    }
    
    fun clearSelection() {
        _selectedStatus.value = null
    }
    
    fun refreshStatuses() {
        loadStatuses()
    }
}