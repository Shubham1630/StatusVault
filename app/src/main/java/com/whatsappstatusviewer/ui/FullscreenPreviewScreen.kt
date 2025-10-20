package com.whatsappstatusviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.whatsappstatusviewer.domain.StatusItem

@Composable
fun FullscreenPreviewDialog(
    statusItem: StatusItem?,
    onDismiss: () -> Unit
) {
    if (statusItem != null) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // Close button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
                
                // Media content
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (statusItem.isVideo) {
                        VideoPreview(
                            statusItem = statusItem,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        ImagePreview(
                            statusItem = statusItem,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ImagePreview(
    statusItem: StatusItem,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(statusItem.file)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = modifier
            .clickable { /* Handle tap to dismiss if needed */ },
        contentScale = ContentScale.Fit
    )
}

@Composable
fun VideoPreview(
    statusItem: StatusItem,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable { /* Handle tap to dismiss if needed */ },
        contentAlignment = Alignment.Center
    ) {
        // For now, we'll show a placeholder with play button
        // In a real app, you'd use ExoPlayer or similar for video playback
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(statusItem.file)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // Play button overlay
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play Video",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}
