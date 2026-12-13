package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckshotandcrosses.game.MAX_SHELL_COUNT
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private val CHAMBER_PREVIEW_SLOT_HEIGHT = 132.dp
private val PREVIEW_SHELL_SIZE = 56.dp
private val PREVIEW_SHELL_GAP = 6.dp

enum class ShellLoaderMode {
    CHAMBERING,
    PUMPING,
    FLASHLIGHT,
}

@Composable
fun ShellLoader(
    previewShellQueue: List<ShellType>,
    showChamberPreview: Boolean,
    mode: ShellLoaderMode,
) {
    Box(
        modifier = Modifier
            .height(CHAMBER_PREVIEW_SLOT_HEIGHT)
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (showChamberPreview) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = when (mode) {
                        ShellLoaderMode.CHAMBERING -> "Chambering shells..."
                        ShellLoaderMode.PUMPING -> "Pumping shotgun..."
                        ShellLoaderMode.FLASHLIGHT -> "Checking chamber..."
                    },
                    autoSize = TextAutoSize.StepBased(maxFontSize = 20.sp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(MAX_SHELL_COUNT) { index ->
                        if (index < previewShellQueue.size) {
                            ShellIcon(
                                shell = previewShellQueue[index],
                                size = PREVIEW_SHELL_SIZE,
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(PREVIEW_SHELL_SIZE)
                                    .alpha(0.35f)
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                        RoundedCornerShape(8.dp),
                                    ),
                            )
                        }

                        if (index < MAX_SHELL_COUNT - 1) {
                            Spacer(modifier = Modifier.size(PREVIEW_SHELL_GAP))
                        }
                    }
                }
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
            mode = ShellLoaderMode.CHAMBERING,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShellLoaderPumpingPreview() {
    BuckshotAndCrossesTheme {
        ShellLoader(
            previewShellQueue = listOf(ShellType.BLANK, ShellType.O),
            showChamberPreview = true,
            mode = ShellLoaderMode.PUMPING,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShellLoaderHiddenPreview() {
    BuckshotAndCrossesTheme {
        ShellLoader(
            previewShellQueue = emptyList(),
            showChamberPreview = false,
            mode = ShellLoaderMode.CHAMBERING,
        )
    }
}

