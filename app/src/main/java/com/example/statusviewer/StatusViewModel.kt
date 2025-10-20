package com.example.statusviewer

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.statusviewer.data.StatusItem
import com.example.statusviewer.data.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StatusViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = StatusRepository(app)

    private val _items = MutableStateFlow<List<StatusItem>>(emptyList())
    val items: StateFlow<List<StatusItem>> = _items

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun load() {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = null
                _items.value = repository.loadStatuses()
            } catch (t: Throwable) {
                _error.value = t.message
            } finally {
                _loading.value = false
            }
        }
    }
}
