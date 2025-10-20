package com.whatsappstatusviewer

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.whatsappstatusviewer.ui.screens.PermissionScreen
import com.whatsappstatusviewer.ui.screens.StatusScreen
import com.whatsappstatusviewer.ui.theme.WhatsAppStatusViewerTheme
import com.whatsappstatusviewer.utils.PermissionUtils

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            WhatsAppStatusViewerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var hasPermissions by remember { mutableStateOf(false) }
                    
                    val requiredPermissions = PermissionUtils.getRequiredPermissions()
                    val permissionsState = rememberMultiplePermissionsState(
                        permissions = requiredPermissions
                    )
                    
                    LaunchedEffect(permissionsState.allPermissionsGranted) {
                        if (permissionsState.allPermissionsGranted) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                hasPermissions = PermissionUtils.hasManageExternalStoragePermission()
                            } else {
                                hasPermissions = true
                            }
                        }
                    }
                    
                    if (hasPermissions) {
                        StatusScreen()
                    } else {
                        PermissionScreen(
                            onPermissionsGranted = { hasPermissions = true }
                        )
                    }
                }
            }
        }
    }
}