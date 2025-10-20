package com.example.statusviewer.viewmodel

import android.content.Context
import android.content.pm.PackageManager
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import android.Manifest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.statusviewer.data.StatusItem
import com.example.statusviewer.data.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val PREFS = "status_viewer_prefs"
private const val KEY_TREE_URI = "tree_uri"

class StatusViewModel : ViewModel() {
    private val repository = StatusRepository()

    private val _uiState = MutableStateFlow(StatusUiState())
    val uiState: StateFlow<StatusUiState> = _uiState

    fun setPersistedTreeUri(uri: Uri) {
        _uiState.value = _uiState.value.copy(persistedTreeUri = uri, hasPersistedTree = true)
    }

    fun setLegacyPermissionGranted(granted: Boolean) {
        _uiState.value = _uiState.value.copy(legacyPermissionGranted = granted)
    }

    fun refresh(context: Context) {
        // Cache a weak context reference via applicationContext for later refresh actions
        _uiState.value = _uiState.value.copy(contextRef = context.applicationContext)

        viewModelScope.launch {
            val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (_uiState.value.persistedTreeUri == null) {
                sp.getString(KEY_TREE_URI, null)?.let { str ->
                    runCatching { Uri.parse(str) }.onSuccess { uri ->
                        _uiState.value = _uiState.value.copy(persistedTreeUri = uri, hasPersistedTree = true)
                    }
                }
            }

            val legacyGranted = if (Build.VERSION.SDK_INT < 29) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
                if (granted && !_uiState.value.legacyPermissionGranted) {
                    _uiState.value = _uiState.value.copy(legacyPermissionGranted = true)
                }
                granted
            } else false

            val items = repository.loadStatuses(
                context = context,
                persistedTreeUri = _uiState.value.persistedTreeUri,
                legacyPermissionGranted = legacyGranted
            )
            _uiState.value = _uiState.value.copy(items = items, isLoading = false)

            // Persist tree URI for future sessions
            _uiState.value.persistedTreeUri?.let { uri ->
                sp.edit().putString(KEY_TREE_URI, uri.toString()).apply()
            }
        }
    }
}

data class StatusUiState(
    val isLoading: Boolean = true,
    val items: List<StatusItem> = emptyList(),
    val persistedTreeUri: Uri? = null,
    val hasPersistedTree: Boolean = false,
    val legacyPermissionGranted: Boolean = false,
    val contextRef: Context? = null
)
