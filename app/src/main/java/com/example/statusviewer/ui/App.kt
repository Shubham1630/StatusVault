package com.example.statusviewer.ui

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.statusviewer.StatusViewModel
import com.example.statusviewer.ui.screens.GridScreen
import com.example.statusviewer.ui.screens.PreviewScreen

@Composable
fun App(viewModel: StatusViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "grid") {
        composable("grid") {
            GridScreen(viewModel, onOpen = { uri, isVideo ->
                navController.navigate("preview/${uri.encode()}?video=$isVideo")
            })
        }
        composable("preview/{uri}?video={video}") { backStack ->
            val uriEncoded = backStack.arguments?.getString("uri") ?: ""
            val isVideo = backStack.arguments?.getString("video")?.toBooleanStrictOrNull() ?: false
            PreviewScreen(uriEncoded.decode(), isVideo, onBack = { navController.popBackStack() })
        }
    }
}

private fun String.encode(): String = java.net.URLEncoder.encode(this, Charsets.UTF_8.name())
private fun String.decode(): String = java.net.URLDecoder.decode(this, Charsets.UTF_8.name())
