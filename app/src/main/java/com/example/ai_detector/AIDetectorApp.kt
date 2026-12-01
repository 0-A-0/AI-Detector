package com.example.ai_detector

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ai_detector.ui.screens.LoadingScreen
import com.example.ai_detector.ui.screens.LobbyScreen
import com.example.ai_detector.ui.screens.ResultsScreen
import kotlinx.serialization.Serializable

@Serializable
object LobbyScreen

@Serializable
object LoadingScreen

@Serializable
object ResultsScreen

@Composable
fun AIDetectorApp(
    sharedImageUri: Uri? = null,
    navController: NavHostController = rememberNavController(),
    viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
) {
    val result by viewModel.resultDetector.collectAsStateWithLifecycle()
    val applicationContext = LocalContext.current.applicationContext
    LaunchedEffect(result.isLoading) {
        if (!result.isLoading && result.mask != null) {
            navController.navigate(ResultsScreen) {
                popUpTo(LoadingScreen) { inclusive = true }
            }
        }
    }
    LaunchedEffect(sharedImageUri) {
        if (sharedImageUri != null) {
            viewModel.detectImage(applicationContext,sharedImageUri)
            navController.navigate(LoadingScreen)
        }
    }
    NavHost(
        navController = navController,
        startDestination = LobbyScreen,
        modifier = Modifier.fillMaxSize()
    ) {
        composable<LobbyScreen> {
            LobbyScreen(
                onLoadImage = { uri ->
                    viewModel.detectImage(applicationContext, uri)
                    navController.navigate(LoadingScreen)
                },
            )
        }
        composable<LoadingScreen> {
            BackHandler { }
            result.image?.let {
                LoadingScreen(
                    it
                )
            }
        }
        composable<ResultsScreen> {
            BackHandler {
                viewModel.resetData()
                navController.popBackStack(LobbyScreen, inclusive = false)
            }
            if (result.image != null && result.mask != null) {
                ResultsScreen(
                    result.image!!,
                    result.mask!!,
                    result.featureImages!!
                )
            }
        }
    }
}

