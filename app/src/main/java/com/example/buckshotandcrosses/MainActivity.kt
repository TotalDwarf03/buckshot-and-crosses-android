package com.example.buckshotandcrosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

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
                Grid()
            }
        }
    }
}

fun generateShells(): List<String> {
    val shellTypes = listOf("x", "o", "blank")

    // Keep between 3 and 5 shells, always including at least one x and one o.
    val shellCount = (3..5).random()
    val shells = mutableListOf("x", "o")
    repeat(shellCount - 2) {
        shells.add(shellTypes.random())
    }
    shells.shuffle()

    return shells
}

private fun buildSortedShellPreview(shells: List<String>): List<String> {
    val shellSortOrder = mapOf(
        "x" to 0,
        "o" to 1,
        "blank" to 2,
    )

    // Reveal in deterministic order so players see composition, not firing order.
    return shells.sortedBy { shellSortOrder[it] ?: Int.MAX_VALUE }
}

@Composable
fun Grid() {
    var board by rememberSaveable { mutableStateOf(List<String?>(9) { null }) }
    var shells by remember { mutableStateOf(generateShells()) }
    var previewShellStack by remember { mutableStateOf(emptyList<String>()) }
    var showChamberPreview by remember { mutableStateOf(false) }
    var chamberPreviewJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    fun playChamberPreview(nextShells: List<String>) {
        val revealOrder = buildSortedShellPreview(nextShells)

        chamberPreviewJob?.cancel()
        chamberPreviewJob = scope.launch {
            showChamberPreview = true
            previewShellStack = emptyList()

            for (shell in revealOrder) {
                // Queue behavior: append each shell at the end as it is revealed.
                previewShellStack = previewShellStack + shell
                delay(320.milliseconds)
            }

            // Hold briefly so the player can memorize the pattern.
            delay(900.milliseconds)

            while (previewShellStack.isNotEmpty()) {
                // Queue behavior: remove from the front one by one.
                previewShellStack = previewShellStack.drop(1)
                delay(260.milliseconds)
            }

            showChamberPreview = false
        }
    }

    LaunchedEffect(Unit) {
        playChamberPreview(shells)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (showChamberPreview) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                Text(
                    text = "Chambering shells...",
                    autoSize = TextAutoSize.StepBased(maxFontSize = 20.sp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (shell in previewShellStack) {
                        ShellIcon(
                            shell = shell,
                            size = 56.dp,
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                    }
                }
            }
        }

        for (row in 0..2) {
            Row {
                for (col in 0..2) {
                    val index = row * 3 + col
                    Cell(
                        symbol = board[index],
                        onClick = {
                            // Prevent user from shooting another shot during animation.
                            if (showChamberPreview) return@Cell

                            if (board[index] == null) {
                                val nextShell = shells.first()
                                shells = shells.drop(1)

                                var newRound = false

                                // Only update the board if a live shell is fired
                                if (nextShell != "blank") {
                                    val updatedBoard = board.toMutableList().apply {
                                        this[index] = nextShell
                                    }
                                    board = updatedBoard

                                    // TODO: Win logic + Turns

                                    // Check for a draw
                                    if (board.all { it != null }) {
                                        // Reset the game after a draw
                                        scope.launch {
                                            delay(500.milliseconds)
                                            board = List(9) { null }
                                            newRound = true
                                        }
                                    }
                                }

                                // If shells are empty after fire or a new round starts,
                                // Regenerate shells
                                if (shells.isEmpty() || newRound) {
                                    val nextShells = generateShells()
                                    shells = nextShells
                                    playChamberPreview(nextShells)
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

// TODO: Update shell icon for real game art
@Composable
fun ShellIcon(
    shell: String,
    size: androidx.compose.ui.unit.Dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .border(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = shell,
            autoSize = TextAutoSize.StepBased(maxFontSize = 26.sp),
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun Cell(symbol: String?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .border(1.dp, MaterialTheme.colorScheme.onSurface)
            .clickable(enabled = symbol == null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (symbol != null) {
            ShellIcon(shell = symbol, size = 60.dp)
        }
    }
}

/* UI Previews */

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
