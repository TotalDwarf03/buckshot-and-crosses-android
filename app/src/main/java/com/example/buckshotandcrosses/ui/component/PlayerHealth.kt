package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

private val HEALTH_POINT_SIZE = 40.dp
private val HEALTH_POINT_GAP = 10.dp

@Composable
fun PlayerHealth(
    currentHealth: Int,
    maxHealth: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(HEALTH_POINT_GAP),
    ) {
        repeat(maxHealth) { index ->
            Image(
                painter = painterResource(id = R.drawable.health_point),
                contentDescription = if (index < currentHealth) "Health point" else "Missing health point",
                modifier = Modifier
                    .size(HEALTH_POINT_SIZE)
                    .alpha(if (index < currentHealth) 1f else 0.3f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerHealthFullPreview() {
    BuckshotAndCrossesTheme {
        PlayerHealth(currentHealth = 3, maxHealth = 3)
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerHealthPartialPreview() {
    BuckshotAndCrossesTheme {
        PlayerHealth(currentHealth = 1, maxHealth = 3)
    }
}
