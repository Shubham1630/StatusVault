package com.example.whatsappstatussaver

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whatsappstatussaver.data.StatusItem
import com.example.whatsappstatussaver.ui.*
import com.example.whatsappstatussaver.ui.theme.StatusVaultTheme

class MainActivity : ComponentActivity() {
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            checkAndRequestManageStoragePermission()
        }
    }
    
    private val manageStorageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        checkPermissionsAndLoad()
    }
    
    private var viewModel: StatusViewModel? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            StatusVaultTheme(darkTheme = true) {
                val vm: StatusViewModel = viewModel()
                viewModel = vm
                
                WhatsAppStatusApp(
                    viewModel = vm,
                    onRequestPermission = { requestPermissions() }
                )
            }
        }
    }
    
    private fun requestPermissions() {
        val permissions = if (viewModel != null) {
            viewModel!!.getRequiredPermissions()
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions)
    }
    
    private fun checkAndRequestManageStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                manageStorageLauncher.launch(intent)
            } else {
                checkPermissionsAndLoad()
            }
        } else {
            checkPermissionsAndLoad()
        }
    }
    
    private fun checkPermissionsAndLoad() {
        val hasPermissions = checkPermissions()
        viewModel?.updatePermissionStatus(hasPermissions)
    }
    
    private fun checkPermissions(): Boolean {
        val permissions = viewModel?.getRequiredPermissions() ?: return false
        val allGranted = permissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
        
        val hasManageStorage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
        
        return allGranted && hasManageStorage
    }
    
    override fun onResume() {
        super.onResume()
        checkPermissionsAndLoad()
    }
}

@Composable
fun WhatsAppStatusApp(
    viewModel: StatusViewModel,
    onRequestPermission: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf<StatusItem?>(null) }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            !viewModel.hasPermission -> {
                PermissionScreen(onRequestPermission = onRequestPermission)
            }
            
            selectedStatus != null -> {
                FullscreenPreview(
                    status = selectedStatus!!,
                    onClose = { selectedStatus = null }
                )
            }
            
            else -> {
                StatusScreen(
                    statuses = viewModel.statuses,
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,
                    onStatusClick = { selectedStatus = it },
                    onRetry = { viewModel.retry() }
                )
            }
        }
    }
}
