package com.example.buckshotandcrosses.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun PlayerHealth(
    currentHealth: Int,
    maxHealth: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Health: $currentHealth/$maxHealth",
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
