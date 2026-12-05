package com.example.buckshotandcrosses.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.buckshotandcrosses.GameViewModel
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.ui.component.Grid
import com.example.buckshotandcrosses.ui.component.ShellLoader
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

@Composable
fun GameScreen() {
    val gameViewModel: GameViewModel = viewModel()

    LaunchedEffect(Unit) {
        gameViewModel.startInitialPreview()
    }

    GameScreenContent(
        state = gameViewModel.state,
        previewShellQueue = gameViewModel.previewShellQueue,
        showChamberPreview = gameViewModel.showChamberPreview,
        onCellClick = gameViewModel::onCellClick,
    )
}

@Composable
private fun GameScreenContent(
    state: GameState,
    previewShellQueue: List<ShellType>,
    showChamberPreview: Boolean,
    onCellClick: (Int) -> Unit,
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ShellLoader(
                    previewShellQueue = previewShellQueue,
                    showChamberPreview = showChamberPreview,
                )

                Grid(
                    state = state,
                    canShoot = !showChamberPreview,
                    onCellClick = onCellClick,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    val previewBoard = listOf(
        ShellType.X, ShellType.O, null,
        null, ShellType.X, null,
        ShellType.O, null, null,
    )

    BuckshotAndCrossesTheme {
        GameScreenContent(
            state = GameState(board = previewBoard, shells = listOf(ShellType.X, ShellType.BLANK)),
            previewShellQueue = listOf(ShellType.X, ShellType.O, ShellType.BLANK),
            showChamberPreview = true,
            onCellClick = {},
        )
    }
}
