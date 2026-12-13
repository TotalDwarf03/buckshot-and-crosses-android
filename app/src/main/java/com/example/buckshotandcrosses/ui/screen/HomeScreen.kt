package com.example.buckshotandcrosses.ui.screen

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.ui.audio.BackgroundMusicPlayer
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private const val PROJECT_URL = "https://github.com/TotalDwarf03/buckshot-and-crosses-android/"

@Composable
fun HomeScreen(onStartGame: () -> Unit) {
    BackgroundMusicPlayer(rawResId = R.raw.home)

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

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    BuckshotAndCrossesTheme {
        HomeScreen(onStartGame = {})
    }
}
