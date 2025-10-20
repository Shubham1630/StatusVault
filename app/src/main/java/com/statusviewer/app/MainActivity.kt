package com.statusviewer.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.statusviewer.app.ui.screens.StatusGridScreen
import com.statusviewer.app.ui.screens.StatusPreviewScreen
import com.statusviewer.app.ui.theme.StatusViewerTheme
import com.statusviewer.app.utils.PermissionUtils
import com.statusviewer.app.viewmodel.StatusViewModel

class MainActivity : ComponentActivity() {
    
    private val manageStorageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (PermissionUtils.hasStoragePermission(this)) {
            recreate() // Restart activity to reload with permissions
        } else {
            Toast.makeText(this, "Storage permission is required", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            StatusViewerTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StatusViewerApp(
                        onRequestManageStorage = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                manageStorageLauncher.launch(
                                    PermissionUtils.getManageStorageIntent(this)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun StatusViewerApp(
    onRequestManageStorage: () -> Unit
) {
    val navController = rememberNavController()
    val viewModel: StatusViewModel = viewModel()
    var hasPermission by remember { mutableStateOf(false) }
    
    // Permission handling for Android 10 and below
    val permissionsState = rememberMultiplePermissionsState(
        permissions = PermissionUtils.getRequiredPermissions().toList()
    )
    
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            hasPermission = permissionsState.allPermissionsGranted
            if (hasPermission) {
                viewModel.loadStatuses()
            }
        }
    }
    
    // Check permissions on start
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            hasPermission = PermissionUtils.hasStoragePermission(navController.context)
            if (hasPermission) {
                viewModel.loadStatuses()
            }
        } else {
            if (permissionsState.allPermissionsGranted) {
                hasPermission = true
                viewModel.loadStatuses()
            }
        }
    }
    
    if (hasPermission) {
        StatusNavigation(navController = navController, viewModel = viewModel)
    } else {
        PermissionRequestScreen(
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    onRequestManageStorage()
                } else {
                    permissionsState.launchMultiplePermissionRequest()
                }
            }
        )
    }
}

@Composable
fun StatusNavigation(
    navController: NavHostController,
    viewModel: StatusViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "grid"
    ) {
        composable("grid") {
            StatusGridScreen(
                viewModel = viewModel,
                onStatusClick = { status ->
                    viewModel.selectStatus(status)
                    navController.navigate("preview")
                }
            )
        }
        
        composable("preview") {
            val selectedStatus by viewModel.selectedStatus
            selectedStatus?.let { status ->
                StatusPreviewScreen(
                    status = status,
                    onBack = {
                        navController.popBackStack()
                        viewModel.clearSelection()
                    }
                )
            }
        }
    }
}

@Composable
fun PermissionRequestScreen(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Storage Permission Required",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "This app needs storage permission to read WhatsApp status files from your device",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = onRequestPermission) {
            Text("Grant Permission")
        }
    }
}