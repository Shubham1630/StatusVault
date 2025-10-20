package com.whatsappstatusviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.whatsappstatusviewer.domain.StatusItem
import com.whatsappstatusviewer.ui.*

class MainActivity : ComponentActivity() {
    
    private lateinit var permissionHandler: PermissionHandler
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        permissionHandler = PermissionHandler(this)
        
        setContent {
            WhatsAppStatusViewerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
    
    @Composable
    fun MainScreen() {
        val viewModel: StatusViewModel = viewModel()
        var selectedStatus by remember { mutableStateOf<StatusItem?>(null) }
        
        // Check permissions on first load
        LaunchedEffect(Unit) {
            permissionHandler.checkAndRequestPermissions { granted ->
                viewModel.setPermissionGranted(granted)
            }
        }
        
        StatusGridScreen(
            viewModel = viewModel,
            onStatusClick = { statusItem ->
                selectedStatus = statusItem
            }
        )
        
        // Fullscreen preview dialog
        FullscreenPreviewDialog(
            statusItem = selectedStatus,
            onDismiss = { selectedStatus = null }
        )
    }
}

@Composable
fun WhatsAppStatusViewerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF4CAF50),
            onPrimary = Color.White,
            primaryContainer = Color(0xFF2E7D32),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFF66BB6A),
            onSecondary = Color.Black,
            secondaryContainer = Color(0xFF1B5E20),
            onSecondaryContainer = Color.White,
            tertiary = Color(0xFF81C784),
            onTertiary = Color.Black,
            tertiaryContainer = Color(0xFF2E7D32),
            onTertiaryContainer = Color.White,
            error = Color(0xFFF44336),
            onError = Color.White,
            errorContainer = Color(0xFFD32F2F),
            onErrorContainer = Color.White,
            background = Color(0xFF121212),
            onBackground = Color.White,
            surface = Color(0xFF1E1E1E),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF2C2C2C),
            onSurfaceVariant = Color(0xFFB3B3B3),
            outline = Color(0xFF666666),
            inverseOnSurface = Color(0xFF121212),
            inverseSurface = Color(0xFFE0E0E0),
            inversePrimary = Color(0xFF4CAF50)
        ),
        content = content
    )
}
