package com.whatsappstatusviewer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.whatsappstatusviewer.data.StatusRepository
import com.whatsappstatusviewer.domain.StatusItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatusViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = StatusRepository(application)
    
    private val _statusItems = MutableLiveData<List<StatusItem>>()
    val statusItems: LiveData<List<StatusItem>> = _statusItems
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _hasPermission = MutableLiveData<Boolean>()
    val hasPermission: LiveData<Boolean> = _hasPermission
    
    fun loadStatuses() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val items = withContext(Dispatchers.IO) {
                    repository.getStatusItems()
                }
                _statusItems.value = items
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun setPermissionGranted(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            loadStatuses()
        }
    }
    
    fun retry() {
        loadStatuses()
    }
}
