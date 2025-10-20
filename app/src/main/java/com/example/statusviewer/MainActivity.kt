package com.example.statusviewer

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.statusviewer.ui.navigation.AppNavHost
import com.example.statusviewer.ui.theme.StatusViewerTheme
import com.example.statusviewer.viewmodel.StatusViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StatusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StatusViewerTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val context = this

                    // Permission + SAF launchers
                    val storagePermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        viewModel.setLegacyPermissionGranted(granted)
                        if (granted) {
                            viewModel.refresh(context)
                        }
                    }

                    val openTreeLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocumentTree()
                    ) { uri: Uri? ->
                        if (uri != null) {
                            runCatching {
                                contentResolver.takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                )
                            }
                            viewModel.setPersistedTreeUri(uri)
                            viewModel.refresh(context)
                        }
                    }

                    // Trigger initial load if possible
                    LaunchedEffect(Unit) {
                        viewModel.refresh(context)
                    }

                    Box(Modifier.fillMaxSize()) {
                        AppNavHost(
                            viewModel = viewModel,
                            requestLegacyPermission = {
                                storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                            },
                            requestTree = { openTreeLauncher.launch(null) }
                        )
                    }
                }
            }
        }
    }
}
