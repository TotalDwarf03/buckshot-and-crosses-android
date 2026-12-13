package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private val ROUND_INDICATOR_SIZE = 40.dp
private val ROUND_INDICATOR_GAP = 10.dp

@Composable
fun RoundWins(
    currentRoundWins: Int,
    requiredRoundWins: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ROUND_INDICATOR_GAP),
    ) {
        repeat(requiredRoundWins) { slotIndex ->
            val isComplete = slotIndex < currentRoundWins
            Image(
                painter = painterResource(id = if (isComplete) R.drawable.round_on else R.drawable.round_off),
                contentDescription = if (isComplete) "Won round" else "Pending round",
                modifier = Modifier
                    .size(ROUND_INDICATOR_SIZE),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoundWinsPreview() {
    BuckshotAndCrossesTheme {
        RoundWins(currentRoundWins = 1, requiredRoundWins = 3)
    }
}

