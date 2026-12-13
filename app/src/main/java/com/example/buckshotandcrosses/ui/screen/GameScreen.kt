package com.example.buckshotandcrosses.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.buckshotandcrosses.DealerDialogue
import com.example.buckshotandcrosses.GameViewModel
import com.example.buckshotandcrosses.R
import com.example.buckshotandcrosses.game.GameItem
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.game.Turn
import com.example.buckshotandcrosses.ui.audio.BackgroundMusicPlayer
import com.example.buckshotandcrosses.ui.audio.GameSoundEffectPlayer
import com.example.buckshotandcrosses.ui.component.DealerDialogueNotification
import com.example.buckshotandcrosses.ui.component.Grid
import com.example.buckshotandcrosses.ui.component.InventoryBottomSheet
import com.example.buckshotandcrosses.ui.component.PlayerHealth
import com.example.buckshotandcrosses.ui.component.PumpShotgun
import com.example.buckshotandcrosses.ui.component.RoundWins
import com.example.buckshotandcrosses.ui.component.ShellLoader
import com.example.buckshotandcrosses.ui.component.ShellLoaderMode
import com.example.buckshotandcrosses.ui.theme.BuckshotAndCrossesTheme

@Composable
fun GameScreen(
    onPlayerDefeated: () -> Unit = {},
    onPlayerVictorious: () -> Unit = {},
) {
    val gameViewModel: GameViewModel = viewModel()
    var showInventorySheet by remember { mutableStateOf(false) }
    val canUseItems = gameViewModel.state.turn == Turn.PLAYER &&
        !gameViewModel.showChamberPreview &&
        !gameViewModel.isPlayerDefeated &&
        !gameViewModel.isPlayerVictorious
    val hasInventoryItems = gameViewModel.inventorySlots.any { it != null }

    LaunchedEffect(Unit) {
        gameViewModel.startInitialPreview()
    }

    LaunchedEffect(gameViewModel.isPlayerDefeated) {
        if (gameViewModel.isPlayerDefeated) {
            onPlayerDefeated()
        }
    }

    LaunchedEffect(gameViewModel.isPlayerVictorious) {
        if (gameViewModel.isPlayerVictorious) {
            onPlayerVictorious()
        }
    }

    BackgroundMusicPlayer(rawResId = R.raw.background_music)
    GameSoundEffectPlayer(
        audioEvents = gameViewModel.pendingAudioEvents,
        onEventConsumed = gameViewModel::consumeAudioEvent,
    )

    if (showInventorySheet) {
        InventoryBottomSheet(
            inventorySlots = gameViewModel.inventorySlots,
            canUseItems = canUseItems,
            onUseItem = { slotIndex ->
                val usedSuccessfully = gameViewModel.useInventoryItem(slotIndex)
                if (usedSuccessfully) {
                    showInventorySheet = false
                }
            },
            onDismiss = { showInventorySheet = false },
        )
    }

    GameScreenContent(
        state = gameViewModel.state,
        previewShellQueue = gameViewModel.previewShellQueue,
        showChamberPreview = gameViewModel.showChamberPreview,
        shellLoaderMode = gameViewModel.shellLoaderMode,
        dealerDialogue = gameViewModel.dealerDialogue,
        playerHealth = gameViewModel.playerHealth,
        maxPlayerHealth = gameViewModel.maxPlayerHealth,
        inventorySlots = gameViewModel.inventorySlots,
        isInventoryEnabled = hasInventoryItems,
        onOpenInventory = { showInventorySheet = true },
        playerRoundWins = gameViewModel.playerRoundWins,
        requiredRoundWins = gameViewModel.requiredRoundWins,
        onCellClick = gameViewModel::onCellClick,
        onPumpShotgun = gameViewModel::pumpShotgun,
        onDismissDialogue = gameViewModel::dismissDealerDialogue,
    )
}

@Composable
private fun GameScreenContent(
    state: GameState,
    previewShellQueue: List<ShellType>,
    showChamberPreview: Boolean,
    shellLoaderMode: ShellLoaderMode,
    dealerDialogue: DealerDialogue?,
    playerHealth: Int,
    maxPlayerHealth: Int,
    inventorySlots: List<GameItem?>,
    isInventoryEnabled: Boolean,
    onOpenInventory: () -> Unit,
    playerRoundWins: Int,
    requiredRoundWins: Int,
    onCellClick: (Int) -> Unit,
    onPumpShotgun: () -> Unit,
    onDismissDialogue: () -> Unit,
) {
    val canPlayerAct = state.turn == Turn.PLAYER && !showChamberPreview

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            DealerDialogueNotification(
                dialogue = dealerDialogue,
                onDismiss = onDismissDialogue,
            )
        },
        floatingActionButton = {
            PumpShotgun(
                onPumpShotgun = onPumpShotgun,
                enabled = canPlayerAct && state.shells.isNotEmpty(),
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerHealth(
                        currentHealth = playerHealth,
                        maxHealth = maxPlayerHealth,
                    )

                    TextButton(
                        onClick = onOpenInventory,
                        enabled = isInventoryEnabled && inventorySlots.any { it != null },
                    ) {
                        Text(text = "Inventory")
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ShellLoader(
                    previewShellQueue = previewShellQueue,
                    showChamberPreview = showChamberPreview,
                    mode = shellLoaderMode,
                )

                Grid(
                    state = state,
                    canShoot = canPlayerAct,
                    onCellClick = onCellClick,
                )

                Spacer(modifier = Modifier.height(16.dp))

                RoundWins(
                    currentRoundWins = playerRoundWins,
                    requiredRoundWins = requiredRoundWins,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    val previewBoard = listOf(
        ShellType.X, ShellType.O, null,
        null, ShellType.X, null,
        ShellType.O, null, null,
    )

    BuckshotAndCrossesTheme {
        GameScreenContent(
            state = GameState(board = previewBoard, shells = listOf(ShellType.X, ShellType.BLANK)),
            previewShellQueue = listOf(ShellType.X, ShellType.O, ShellType.BLANK),
            showChamberPreview = true,
            shellLoaderMode = ShellLoaderMode.CHAMBERING,
            dealerDialogue = DealerDialogue(id = 1, message = "Dealer: Watch closely."),
            playerHealth = 2,
            maxPlayerHealth = 3,
            inventorySlots = listOf(GameItem.JAMMER, null),
            isInventoryEnabled = true,
            onOpenInventory = {},
            playerRoundWins = 1,
            requiredRoundWins = 2,
            onCellClick = {},
            onPumpShotgun = {},
            onDismissDialogue = {},
        )
    }
}
