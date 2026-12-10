package com.example.buckshotandcrosses.ui.component

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun PumpShotgun(
    onPumpShotgun: () -> Unit,
    enabled: Boolean,
) {
    Button(
        onClick = onPumpShotgun,
        enabled = enabled,
    ) {
        Text(text = "Pump Shotgun")
    }
}
