package com.example.buckshotandcrosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
                        Game()
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStartGame: () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.buckshot_and_crosses_logo),
                    contentDescription = "Buckshot and Crosses Logo",
                    modifier = Modifier.fillMaxWidth(0.8f),
                )
                Spacer(modifier = Modifier.height(24.dp))
                TextButton(onClick = onStartGame) {
                    Text(text = "Start Game", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                val uriHandler = LocalUriHandler.current
                TextButton(onClick = { uriHandler.openUri(PROJECT_URL) }) {
                    Text(text = "View Project on GitHub", fontSize = 24.sp)
                }
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .padding(vertical = 12.dp),
                    thickness = 2.dp,
                )
                Text(
                    text = "Made by Kieran Pritchard",
                    autoSize = TextAutoSize.StepBased(maxFontSize = 18.sp),
                )
            }
        }
    }
}

@Composable
fun Game() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Game Screen",
                    autoSize = TextAutoSize.StepBased(
                        maxFontSize = 36.sp,
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )

            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    BuckshotAndCrossesTheme {
        HomeScreen(onStartGame = {})
    }
}

@Preview(showBackground = true)
@Composable
fun GamePreview() {
    BuckshotAndCrossesTheme {
        Game()
    }
}

