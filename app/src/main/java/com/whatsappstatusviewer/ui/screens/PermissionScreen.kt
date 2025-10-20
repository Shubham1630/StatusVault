package com.whatsappstatusviewer.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.whatsappstatusviewer.R
import com.whatsappstatusviewer.utils.PermissionUtils

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(
    onPermissionsGranted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requiredPermissions = PermissionUtils.getRequiredPermissions()
    
    val permissionsState = rememberMultiplePermissionsState(
        permissions = requiredPermissions
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            // Check for manage external storage permission on Android 11+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (PermissionUtils.hasManageExternalStoragePermission()) {
                    onPermissionsGranted()
                }
            } else {
                onPermissionsGranted()
            }
        }
    }
    
    val manageStorageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (PermissionUtils.hasManageExternalStoragePermission() && 
                permissionsState.allPermissionsGranted) {
                onPermissionsGranted()
            }
        }
    }
    
    LaunchedEffect(Unit) {
        if (permissionsState.allPermissionsGranted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (PermissionUtils.hasManageExternalStoragePermission()) {
                    onPermissionsGranted()
                }
            } else {
                onPermissionsGranted()
            }
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.permission_required),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        Button(
            onClick = {
                if (!permissionsState.allPermissionsGranted) {
                    permissionsState.launchMultiplePermissionRequest()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && 
                          !PermissionUtils.hasManageExternalStoragePermission()) {
                    val intent = PermissionUtils.createManageExternalStorageIntent(context)
                    manageStorageLauncher.launch(intent)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.grant_permission))
        }
    }
}