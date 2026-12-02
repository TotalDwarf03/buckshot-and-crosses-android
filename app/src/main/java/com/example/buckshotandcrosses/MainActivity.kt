package com.example.buckshotandcrosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private const val HOME_ROUTE = "home"
private const val GAME_ROUTE = "game"

private const val PROJECT_URL = "https://github.com/TotalDwarf03/buckshot-and-crosses-android/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BuckshotAndCrossesTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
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
                                Game(
                                    onBackHome = {
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStartGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Buckshot and Crosses",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onStartGame) {
            Text(text = "Start Game", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        val uriHandler = LocalUriHandler.current
        Button(onClick = { uriHandler.openUri(PROJECT_URL) }) {
            Text(text = "View Project on GitHub", fontSize = 18.sp)
        }
    }
}

@Composable
fun Game(onBackHome: () -> Unit) {
    Text("Game!!")

    Button(onClick = onBackHome) {
        Text(text = "Back to Home", fontSize = 18.sp)
    }
}
