package com.example.buckshotandcrosses.ui.component

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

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

@Preview(showBackground = true)
@Composable
private fun PumpShotgunEnabledPreview() {
    BuckshotAndCrossesTheme {
        PumpShotgun(onPumpShotgun = {}, enabled = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun PumpShotgunDisabledPreview() {
    BuckshotAndCrossesTheme {
        PumpShotgun(onPumpShotgun = {}, enabled = false)
    }
}
