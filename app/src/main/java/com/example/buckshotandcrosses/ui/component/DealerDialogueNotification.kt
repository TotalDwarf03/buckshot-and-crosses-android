package com.example.buckshotandcrosses.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.buckshotandcrosses.DealerDialogue
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme
import kotlinx.coroutines.delay

private const val DEALER_DIALOGUE_AUTO_DISMISS_MS = 4_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealerDialogueNotification(
    dialogue: DealerDialogue?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (dialogue == null) return

    key(dialogue.id) {
        val dismissState = rememberSwipeToDismissBoxState()

        LaunchedEffect(Unit) {
            delay(DEALER_DIALOGUE_AUTO_DISMISS_MS)
            onDismiss()
        }

        LaunchedEffect(dismissState.currentValue) {
            if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                onDismiss()
            }
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 10.dp),
        ) {
            SwipeToDismissBox(
                state = dismissState,
                backgroundContent = {},
                content = {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.buckshot_and_crosses_logo),
                                contentDescription = "Dealer avatar",
                                modifier = Modifier.size(36.dp),
                            )

                            AnimatedContent(
                                targetState = dialogue.message,
                                label = "dealer-dialogue",
                            ) { message ->
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DealerDialogueNotificationPreview() {
    BuckshotAndCrossesTheme {
        DealerDialogueNotification(
            dialogue = DealerDialogue(id = 1, message = "Dealer: Time to make your move."),
            onDismiss = {},
        )
    }
}
