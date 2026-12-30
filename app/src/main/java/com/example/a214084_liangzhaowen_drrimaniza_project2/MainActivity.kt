package com.example.a214084_liangzhaowen_drrimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a214084_liangzhaowen_drrimaniza_project2.ui.theme.AquaTrackTheme

// ⭐️ [Project 2] 9 屏 Navigation
// 路由：home, add_log, history, calculator, weather_api, sensor_gps, community_cloud, profile, about_sdg
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AquaTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val sharedViewModel: AppViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") { HomeScreen(navController, sharedViewModel) }
                        composable("add_log") { AddLogScreen(navController, sharedViewModel) }
                        composable("history") { HistoryScreen(navController, sharedViewModel) }
                        composable("calculator") { CalculatorScreen(navController, sharedViewModel) }
                        composable("weather_api") { WeatherScreen(navController, sharedViewModel) }
                        composable("sensor_gps") { SensorScreen(navController, sharedViewModel) }
                        composable("community_cloud") { CommunityScreen(navController, sharedViewModel) }
                        composable("profile") { ProfileScreen(navController, sharedViewModel) }
                        composable("about_sdg") { AboutScreen(navController) }
                    }
                }
            }
        }
    }
}