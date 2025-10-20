package com.whatsappstatusviewer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.whatsappstatusviewer.R
import com.whatsappstatusviewer.data.StatusItem
import com.whatsappstatusviewer.ui.components.FullscreenPreview
import com.whatsappstatusviewer.ui.components.StatusGrid
import com.whatsappstatusviewer.viewmodel.StatusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusScreen(
    modifier: Modifier = Modifier,
    viewModel: StatusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedStatus by remember { mutableStateOf<StatusItem?>(null) }
    
    LaunchedEffect(Unit) {
        viewModel.loadStatuses()
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        Column {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) }
            )
            
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(stringResource(R.string.loading))
                        }
                    }
                }
                
                uiState.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Text(
                                text = uiState.error,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { 
                                viewModel.clearError()
                                viewModel.loadStatuses() 
                            }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                
                uiState.statuses.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.no_statuses_found),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadStatuses() }) {
                                Text("Refresh")
                            }
                        }
                    }
                }
                
                else -> {
                    StatusGrid(
                        statuses = uiState.statuses,
                        onStatusClick = { status -> selectedStatus = status },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        
        // Fullscreen preview overlay
        selectedStatus?.let { status ->
            FullscreenPreview(
                status = status,
                onClose = { selectedStatus = null }
            )
        }
    }
}