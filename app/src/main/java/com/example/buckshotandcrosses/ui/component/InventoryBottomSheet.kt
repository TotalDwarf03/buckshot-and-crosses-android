package com.example.buckshotandcrosses.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.buckshotandcrosses.game.GameItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryBottomSheet(
    inventorySlots: List<GameItem?>,
    canUseItems: Boolean,
    onUseItem: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Inventory",
                style = MaterialTheme.typography.titleLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                inventorySlots.forEachIndexed { index, item ->
                    InventorySlotCard(
                        modifier = Modifier.weight(1f),
                        item = item,
                        canUseItems = canUseItems,
                        onClick = { onUseItem(index) },
                    )
                }
            }

            if (!canUseItems) {
                Text(
                    text = "Items can only be used during your turn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun InventorySlotCard(
    item: GameItem?,
    canUseItems: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEnabled = item != null && canUseItems

    Card(
        modifier = modifier.clickable(enabled = isEnabled, onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (item == null) {
                Text(
                    text = "Empty Slot",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "No item",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = item.tooltip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
