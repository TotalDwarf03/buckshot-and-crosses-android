package com.example.buckshotandcrosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.buckshotandcrosses.ui.screen.GameScreen
import com.example.buckshotandcrosses.ui.screen.HomeScreen
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private const val HOME_ROUTE = "home"
private const val GAME_ROUTE = "game"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BuckshotAndCrossesTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = HOME_ROUTE,
                ) {
                    composable(HOME_ROUTE) {
                        HomeScreen(
                            onStartGame = { navController.navigate(GAME_ROUTE) },
                        )
                    }

                    composable(GAME_ROUTE) {
                        GameScreen()
                    }
                }
            }
        }
    }
}
