package com.example.ecosortai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecosortai.ui.screens.*
import com.example.ecosortai.ui.theme.EcoSortAITheme
import com.example.ecosortai.viewmodel.EcoSortViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoSortAITheme {
                val navController = rememberNavController()
                val viewModel: EcoSortViewModel = viewModel()
                
                NavHost(navController = navController, startDestination = "auth") {
                    composable("auth") {
                        AuthScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("home") {
                        HomeScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("camera") {
                        CameraScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("result") {
                        ResultScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("map") {
                        MapScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("community") {
                        CommunityScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("account") {
                        AccountScreen(navController = navController, viewModel = viewModel)
                    }
                }
            }
        }
    }
}