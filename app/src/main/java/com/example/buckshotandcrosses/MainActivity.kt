package com.example.buckshotandcrosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.buckshotandcrosses.ui.screen.GameScreen
import com.example.buckshotandcrosses.ui.screen.HomeScreen
import com.example.buckshotandcrosses.ui.screen.WinLossScreen
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private const val HOME_ROUTE = "home"
private const val GAME_ROUTE = "game"
private const val RESULT_ROUTE_BASE = "result"
private const val RESULT_OUTCOME_ARG = "outcome"
private const val RESULT_ROUTE = "$RESULT_ROUTE_BASE/{$RESULT_OUTCOME_ARG}"
private const val OUTCOME_WIN = "win"
private const val OUTCOME_LOSS = "loss"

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
                        GameScreen(
                            onPlayerDefeated = {
                                navController.navigate("$RESULT_ROUTE_BASE/$OUTCOME_LOSS") {
                                    popUpTo(GAME_ROUTE) { inclusive = true }
                                }
                            },
                            onPlayerVictorious = {
                                navController.navigate("$RESULT_ROUTE_BASE/$OUTCOME_WIN") {
                                    popUpTo(GAME_ROUTE) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(
                        route = RESULT_ROUTE,
                        arguments = listOf(
                            navArgument(RESULT_OUTCOME_ARG) {
                                type = NavType.StringType
                            },
                        ),
                    ) { backStackEntry ->
                        val outcome = backStackEntry.arguments?.getString(RESULT_OUTCOME_ARG)
                        val didPlayerWin = outcome == OUTCOME_WIN

                        WinLossScreen(
                            didPlayerWin = didPlayerWin,
                            onPlayAgain = {
                                navController.navigate(GAME_ROUTE) {
                                    popUpTo(HOME_ROUTE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            onGoHome = {
                                navController.navigate(HOME_ROUTE) {
                                    popUpTo(HOME_ROUTE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
