package com.example.whatsappstatussaver.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whatsappstatussaver.data.StatusItem
import com.example.whatsappstatussaver.data.StatusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatusViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = StatusRepository(application)
    
    var statuses by mutableStateOf<List<StatusItem>>(emptyList())
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    var hasPermission by mutableStateOf(false)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    /**
     * Get required permissions based on Android version
     */
    fun getRequiredPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO
                )
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            else -> {
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            }
        }
    }
    
    /**
     * Check if we need MANAGE_EXTERNAL_STORAGE permission (Android 11+)
     */
    fun needsManageExternalStorage(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    }
    
    /**
     * Check if MANAGE_EXTERNAL_STORAGE permission is granted
     */
    fun hasManageExternalStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }
    
    /**
     * Get intent to request MANAGE_EXTERNAL_STORAGE permission
     */
    fun getManageStorageIntent(context: Context): Intent {
        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
        intent.data = Uri.parse("package:${context.packageName}")
        return intent
    }
    
    /**
     * Update permission status
     */
    fun updatePermissionStatus(granted: Boolean) {
        hasPermission = granted
        if (granted) {
            loadStatuses()
        }
    }
    
    /**
     * Load statuses from device storage
     */
    fun loadStatuses() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            try {
                val fetchedStatuses = withContext(Dispatchers.IO) {
                    repository.fetchStatuses()
                }
                
                statuses = fetchedStatuses
                
                if (fetchedStatuses.isEmpty()) {
                    errorMessage = "No WhatsApp statuses found. Make sure WhatsApp is installed and has some statuses."
                }
            } catch (e: Exception) {
                errorMessage = "Error loading statuses: ${e.message}"
                statuses = emptyList()
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Retry loading statuses
     */
    fun retry() {
        loadStatuses()
    }
}
