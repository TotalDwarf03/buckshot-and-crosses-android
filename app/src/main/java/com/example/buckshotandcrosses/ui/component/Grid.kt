package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

@Composable
fun Grid(
    state: GameState,
    canShoot: Boolean,
    onCellClick: (Int) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        for (row in 0..2) {
            Row {
                for (col in 0..2) {
                    val index = row * 3 + col
                    Cell(
                        symbol = state.board[index],
                        canClick = canShoot,
                        onClick = {
                            onCellClick(index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ShellIcon(
    shell: ShellType,
    size: Dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .border(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                RoundedCornerShape(8.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = shell.loaderDrawableRes),
            contentDescription = shell.loaderContentDescription,
            modifier = Modifier.size(size * 0.75f),
        )
    }
}

@Composable
fun Cell(symbol: ShellType?, canClick: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .border(1.dp, MaterialTheme.colorScheme.onSurface)
            .clickable(enabled = symbol == null && canClick) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (symbol != null) {
            Image(
                painter = painterResource(id = symbol.loaderDrawableRes),
                contentDescription = symbol.loaderContentDescription,
                modifier = Modifier.size(60.dp),
            )
        }
    }
}

private val ShellType.loaderDrawableRes: Int
    get() = when (this) {
        ShellType.X -> R.drawable.x_shell
        ShellType.O -> R.drawable.o_shell
        ShellType.BLANK -> R.drawable.blank_shell
    }

private val ShellType.loaderContentDescription: String
    get() = when (this) {
        ShellType.X -> "X shell"
        ShellType.O -> "O shell"
        ShellType.BLANK -> "Blank shell"
    }

@Preview(showBackground = true)
@Composable
private fun GridPreview() {
    val previewBoard = listOf(
        ShellType.X, ShellType.O, null,
        null, ShellType.X, null,
        ShellType.O, null, null,
    )

    BuckshotAndCrossesTheme {
        Grid(
            state = GameState(board = previewBoard, shells = emptyList()),
            canShoot = true,
            onCellClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CellPreview() {
    BuckshotAndCrossesTheme {
        Cell(symbol = ShellType.O, canClick = false, onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ShellIconPreview() {
    BuckshotAndCrossesTheme {
        ShellIcon(shell = ShellType.X, size = 56.dp)
    }
}

