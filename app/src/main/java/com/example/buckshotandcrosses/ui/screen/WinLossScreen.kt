package com.example.buckshotandcrosses.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.ui.audio.BackgroundMusicPlayer
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

@Composable
fun WinLossScreen(
    didPlayerWin: Boolean,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit,
) {
    val title = if (didPlayerWin) "You Win" else "You Lose"

    BackgroundMusicPlayer(rawResId = R.raw.end)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = title, fontSize = 42.sp)
            Button(
                modifier = Modifier.padding(top = 24.dp),
                onClick = onPlayAgain,
            ) {
                Text(text = "Play Again")
            }
            Button(
                modifier = Modifier.padding(top = 12.dp),
                onClick = onGoHome,
            ) {
                Text(text = "Back to Home")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WinLossScreenPreview() {
    BuckshotAndCrossesTheme {
        WinLossScreen(
            didPlayerWin = false,
            onPlayAgain = {},
            onGoHome = {},
        )
    }
}
