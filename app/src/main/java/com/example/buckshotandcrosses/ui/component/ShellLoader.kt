package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

@Composable
fun ShellLoader(
    previewShellQueue: List<ShellType>,
    showChamberPreview: Boolean,
) {
    if (!showChamberPreview) return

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
            for (shell in previewShellQueue) {
                ShellIcon(
                    shell = shell,
                    size = 56.dp,
                )
                Spacer(modifier = Modifier.size(6.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShellLoaderPreview() {
    BuckshotAndCrossesTheme {
        ShellLoader(
            previewShellQueue = listOf(ShellType.X, ShellType.O, ShellType.BLANK),
            showChamberPreview = true,
        )
    }
}
