package com.example.statusviewer.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.statusviewer.R
import com.example.statusviewer.data.StatusItem
import com.example.statusviewer.viewmodel.StatusUiState
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GridScreen(
    stateFlow: StateFlow<StatusUiState>,
    onRefresh: (Context) -> Unit,
    onOpenPreview: (StatusItem) -> Unit,
    requestLegacyPermission: () -> Unit,
    requestTree: () -> Unit
) {
    val state by stateFlow.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Status Viewer") },
                actions = {
                    IconButton(onClick = { state.contextRef?.let { onRefresh(it) } }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                // Android < 29 requires legacy storage permission
                Build.VERSION.SDK_INT < 29 && !state.legacyPermissionGranted -> {
                    PermissionPrompt(
                        text = state.contextRef?.getString(R.string.request_storage_permission) ?: "Storage permission required",
                        buttonText = state.contextRef?.getString(R.string.grant_storage) ?: "Grant storage",
                        onClick = requestLegacyPermission
                    )
                }

                // Android 29+ requires SAF tree persisted
                Build.VERSION.SDK_INT >= 29 && !state.hasPersistedTree -> {
                    PermissionPrompt(
                        text = state.contextRef?.getString(R.string.open_whatsapp_statuses_folder) ?: "Grant access to WhatsApp Statuses folder",
                        buttonText = state.contextRef?.getString(R.string.grant_access) ?: "Grant access",
                        onClick = requestTree
                    )
                }

                state.items.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Text(
                            text = state.contextRef?.getString(R.string.no_statuses) ?: "No statuses found",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 120.dp),
                        contentPadding = PaddingValues(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(state.items, key = { it.uri.toString() }) { item ->
                            AsyncImage(
                                model = ImageRequest.Builder(state.contextRef!!)
                                    .data(item.uri)
                                    .build(),
                                contentDescription = item.displayName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPreview(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionPrompt(text: String, buttonText: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = Icons.Default.Folder, contentDescription = null)
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(12.dp)
        )
        Button(onClick = onClick) {
            Text(buttonText)
        }
    }
}
