package com.example.statusviewer.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.statusviewer.ui.screens.GridScreen
import com.example.statusviewer.ui.screens.PreviewScreen
import com.example.statusviewer.viewmodel.StatusViewModel

object Routes {
    const val GRID = "grid"
    const val PREVIEW = "preview/{uri}/{isVideo}"
}

@Composable
fun AppNavHost(
    viewModel: StatusViewModel,
    requestLegacyPermission: () -> Unit,
    requestTree: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.GRID, modifier = modifier) {
        composable(Routes.GRID) {
            GridScreen(
                stateFlow = viewModel.uiState,
                onRefresh = { viewModel.refresh(it) },
                onOpenPreview = { item ->
                    val encoded = Uri.encode(item.uri.toString())
                    navController.navigate("preview/$encoded/${item.isVideo}")
                },
                requestLegacyPermission = requestLegacyPermission,
                requestTree = requestTree
            )
        }
        composable(
            route = Routes.PREVIEW,
            arguments = listOf(
                navArgument("uri") { type = NavType.StringType },
                navArgument("isVideo") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val uriStr = backStackEntry.arguments?.getString("uri") ?: ""
            val isVideo = backStackEntry.arguments?.getBoolean("isVideo") ?: false
            PreviewScreen(uri = Uri.parse(Uri.decode(uriStr)), isVideo = isVideo, onBack = { navController.popBackStack() })
        }
    }
}
