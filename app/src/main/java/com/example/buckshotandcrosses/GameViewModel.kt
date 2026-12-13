package com.example.buckshotandcrosses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.INITIAL_PLAYER_HEALTH
import com.example.buckshotandcrosses.game.INITIAL_ROUND_WINS
import com.example.buckshotandcrosses.game.MAX_PLAYER_HEALTH
import com.example.buckshotandcrosses.game.REQUIRED_ROUND_WINS
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.game.ShotResolution
import com.example.buckshotandcrosses.game.Turn
import com.example.buckshotandcrosses.game.applyDealerRoundToPlayerHealth
import com.example.buckshotandcrosses.game.applyPlayerRoundWinProgress
import com.example.buckshotandcrosses.game.buildSortedShellPreview
import com.example.buckshotandcrosses.game.dealerTurn
import com.example.buckshotandcrosses.game.generateShells
import com.example.buckshotandcrosses.game.resolvePump
import com.example.buckshotandcrosses.game.resolveShot
import com.example.buckshotandcrosses.game.shouldDealerPump
import com.example.buckshotandcrosses.ui.component.ShellLoaderMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val INITIAL_PREVIEW_DELAY = 500.milliseconds
private val ROUND_RESET_DELAY = 500.milliseconds
private val SHELL_REVEAL_STEP_DELAY = 320.milliseconds
private val SHELL_REVEAL_HOLD_DELAY = 900.milliseconds
private val SHELL_HIDE_STEP_DELAY = 260.milliseconds
private val PUMP_HOLD_DELAY = 650.milliseconds
private val PUMP_TO_RELOAD_PAUSE_DELAY = 550.milliseconds
private val ANIMATION_POLL_DELAY = 16.milliseconds
private val DEALER_THINKING_DELAY = 850.milliseconds
private val DEALER_POST_ACTION_DELAY = 900.milliseconds
private val DEALER_DIALOGUE_READ_DELAY_MS = 1_800L

class GameViewModel : ViewModel() {
    var state by mutableStateOf(GameState(shells = generateShells()))
        private set

    var previewShellQueue by mutableStateOf(emptyList<ShellType>())
        private set

    var showChamberPreview by mutableStateOf(false)
        private set

    var shellLoaderMode by mutableStateOf(ShellLoaderMode.CHAMBERING)
        private set

    var dealerDialogue by mutableStateOf<DealerDialogue?>(null)
        private set

    var playerHealth by mutableStateOf(INITIAL_PLAYER_HEALTH)
        private set

    val maxPlayerHealth: Int = MAX_PLAYER_HEALTH

    var isPlayerDefeated by mutableStateOf(false)
        private set

    var playerRoundWins by mutableStateOf(INITIAL_ROUND_WINS)
        private set

    val requiredRoundWins: Int = REQUIRED_ROUND_WINS

    var isPlayerVictorious by mutableStateOf(false)
        private set

    private var chamberPreviewJob: Job? = null
    private var dealerTurnJob: Job? = null
    private var turnHandoffJob: Job? = null
    private var hasStartedInitialPreview = false
    private var dialogueIdCounter = 0L
    private var lastDialogueShownAtMs = 0L

    fun startInitialPreview() {
        if (hasStartedInitialPreview) return
        hasStartedInitialPreview = true

        viewModelScope.launch {
            // Let the screen transition settle before the first chamber animation.
            delay(INITIAL_PREVIEW_DELAY)
            playChamberPreview(state.shells)
        }
    }

    fun onCellClick(index: Int) {
        if (isPlayerVictorious) return
        if (isPlayerDefeated) return
        if (showChamberPreview) return
        if (state.turn != Turn.PLAYER) return
        if (state.board[index] != null) return

        val nextShell = state.shells.firstOrNull() ?: return
        val remainingShells = state.shells.drop(1)

        val resolution = resolveShot(
            board = state.board,
            shell = nextShell,
            cellIndex = index,
        )

        state = state.copy(
            board = resolution.board,
            shells = remainingShells,
            turn = Turn.DEALER,
        )

        announcePlayerShot(nextShell, resolution)

        if (resolution.isWin) {
            val roundWinProgress = applyPlayerRoundWinProgress(
                currentRoundWins = playerRoundWins,
                playerWonRound = true,
            )
            playerRoundWins = roundWinProgress.currentRoundWins

            viewModelScope.launch {
                delay(ROUND_RESET_DELAY)

                if (roundWinProgress.isPlayerVictorious) {
                    isPlayerVictorious = true
                } else {
                    startNewRound()
                }
            }
            return
        }

        if (resolution.isDraw) {
            viewModelScope.launch {
                delay(ROUND_RESET_DELAY)
                startNewRound()
            }
            return
        }

        if (remainingShells.isEmpty()) {
            reloadShells()
        }

        scheduleDealerTurnAfterAnimations()
    }

    fun pumpShotgun() {
        if (isPlayerVictorious) return
        if (isPlayerDefeated) return
        if (showChamberPreview) return
        if (state.turn != Turn.PLAYER) return

        applyPump(currentTurn = Turn.PLAYER)
    }

    fun dismissDealerDialogue() {
        dealerDialogue = null
    }

    private fun scheduleDealerTurnAfterAnimations() {
        if (state.turn != Turn.DEALER) return

        turnHandoffJob?.cancel()
        dealerTurnJob?.cancel()
        dealerTurnJob = viewModelScope.launch {
            waitForAnimationsToFinish()
            delay(DEALER_THINKING_DELAY)
            waitForDialogueReadTime()
            applyDealerTurn()
        }
    }

    private suspend fun waitForAnimationsToFinish() {
        while (isAnyAnimationPlaying()) {
            delay(ANIMATION_POLL_DELAY)
        }
    }

    private fun isAnyAnimationPlaying(): Boolean = showChamberPreview

    private fun applyDealerTurn() {
        if (state.turn != Turn.DEALER) return

        if (shouldDealerPump(state.shells)) {
            applyPump(currentTurn = Turn.DEALER)
            return
        }

        val dealerResolution = dealerTurn(state)
        val shellsAfterDealer = removeOneShell(state.shells, dealerResolution.firedShell)

        state = state.copy(
            board = dealerResolution.board,
            shells = shellsAfterDealer,
            turn = Turn.DEALER,
        )

        announceDealerShot(dealerResolution)

        if (dealerResolution.isWin) {
            val healthState = applyDealerRoundToPlayerHealth(
                currentHealth = playerHealth,
                dealerWon = true,
            )
            playerHealth = healthState.currentHealth

            viewModelScope.launch {
                delay(DEALER_POST_ACTION_DELAY)
                waitForDialogueReadTime()

                if (healthState.isPlayerDefeated) {
                    isPlayerDefeated = true
                } else {
                    delay(ROUND_RESET_DELAY)
                    startNewRound()
                }
            }
            return
        }

        if (dealerResolution.isDraw) {
            viewModelScope.launch {
                delay(DEALER_POST_ACTION_DELAY)
                waitForDialogueReadTime()
                delay(ROUND_RESET_DELAY)
                startNewRound()
            }
            return
        }

        if (shellsAfterDealer.isEmpty()) {
            reloadShells()
        }

        turnHandoffJob?.cancel()
        turnHandoffJob = viewModelScope.launch {
            delay(DEALER_POST_ACTION_DELAY)
            waitForDialogueReadTime()
            state = state.copy(turn = Turn.PLAYER)
        }
    }

    private fun applyPump(currentTurn: Turn) {
        val pumpResolution = resolvePump(state.shells, currentTurn) ?: return
        val dealerHandingBackTurn =
            currentTurn == Turn.DEALER && pumpResolution.nextTurn == Turn.PLAYER
        val visibleTurn = if (dealerHandingBackTurn) {
            Turn.DEALER
        } else {
            pumpResolution.nextTurn
        }

        state = state.copy(
            shells = pumpResolution.remainingShells,
            turn = visibleTurn,
        )

        announcePump(currentTurn, pumpResolution.ejectedShell)

        playPumpPreview(pumpResolution.ejectedShell)

        if (pumpResolution.remainingShells.isEmpty()) {
            scheduleReloadAfterAnimations(pumpResolution.nextTurn)
            return
        }

        if (pumpResolution.nextTurn == Turn.DEALER) {
            scheduleDealerTurnAfterAnimations()
            return
        }

        if (dealerHandingBackTurn) {
            turnHandoffJob?.cancel()
            turnHandoffJob = viewModelScope.launch {
                waitForAnimationsToFinish()
                delay(DEALER_POST_ACTION_DELAY)
                waitForDialogueReadTime()
                state = state.copy(turn = Turn.PLAYER)
            }
        }
    }

    private fun scheduleReloadAfterAnimations(nextTurn: Turn) {
        dealerTurnJob?.cancel()
        dealerTurnJob = viewModelScope.launch {
            waitForAnimationsToFinish()
            delay(PUMP_TO_RELOAD_PAUSE_DELAY)
            waitForDialogueReadTime()
            reloadShells()

            if (nextTurn == Turn.DEALER) {
                waitForAnimationsToFinish()
                applyDealerTurn()
                return@launch
            }

            if (state.turn != nextTurn) {
                waitForAnimationsToFinish()
                delay(DEALER_POST_ACTION_DELAY)
                waitForDialogueReadTime()
                state = state.copy(turn = nextTurn)
            }
        }
    }

    private suspend fun waitForDialogueReadTime() {
        val elapsedMs = System.currentTimeMillis() - lastDialogueShownAtMs
        val remainingMs = DEALER_DIALOGUE_READ_DELAY_MS - elapsedMs
        if (remainingMs > 0) {
            delay(remainingMs.milliseconds)
        }
    }

    private fun removeOneShell(shells: List<ShellType>, shellToRemove: ShellType): List<ShellType> {
        val removalIndex = shells.indexOf(shellToRemove)
        if (removalIndex == -1) return shells

        val mutableShells = shells.toMutableList()
        mutableShells.removeAt(removalIndex)
        return mutableShells
    }

    private fun startNewRound() {
        val nextShells = generateShells()
        state = GameState(shells = nextShells, turn = Turn.PLAYER)
        playChamberPreview(nextShells)
    }

    private fun reloadShells() {
        val nextShells = generateShells()
        state = state.copy(shells = nextShells)
        playChamberPreview(nextShells)
    }

    private fun announcePlayerShot(shell: ShellType, resolution: ShotResolution) {
        val key = when {
            resolution.isWin -> DealerDialogueKey.PLAYER_WIN
            resolution.isDraw -> DealerDialogueKey.RESET
            shell == ShellType.BLANK -> DealerDialogueKey.BLANK
            else -> null
        }

        key?.let(::showDealerDialogue)
    }

    private fun announceDealerShot(resolution: ShotResolution) {
        val key = when {
            resolution.isWin -> DealerDialogueKey.DEALER_WIN
            resolution.isDraw -> DealerDialogueKey.RESET
            resolution.firedShell == ShellType.BLANK -> DealerDialogueKey.MISTAKE
            else -> DealerDialogueKey.PLAYER_TURN
        }

        showDealerDialogue(key)
    }

    private fun announcePump(currentTurn: Turn, ejectedShell: ShellType) {
        val key = when (currentTurn) {
            Turn.PLAYER -> if (ejectedShell == ShellType.BLANK) {
                DealerDialogueKey.EJECT
            } else {
                DealerDialogueKey.LIVE
            }

            Turn.DEALER -> if (ejectedShell == ShellType.BLANK) {
                null
            } else {
                DealerDialogueKey.MISTAKE
            }
        }

        key?.let(::showDealerDialogue)
    }

    private fun showDealerDialogue(key: DealerDialogueKey) {
        val message = chooseRandomDialogue(key)
        dialogueIdCounter += 1
        lastDialogueShownAtMs = System.currentTimeMillis()
        dealerDialogue = DealerDialogue(id = dialogueIdCounter, message = message)
    }

    private fun playChamberPreview(nextShells: List<ShellType>) {
        val revealOrder = buildSortedShellPreview(nextShells)

        chamberPreviewJob?.cancel()
        chamberPreviewJob = viewModelScope.launch {
            shellLoaderMode = ShellLoaderMode.CHAMBERING
            showChamberPreview = true
            previewShellQueue = emptyList()

            for (shell in revealOrder) {
                // Queue behavior: append each shell at the end as it is revealed.
                previewShellQueue = previewShellQueue + shell
                delay(SHELL_REVEAL_STEP_DELAY)
            }

            // Hold briefly so the player can memorize the pattern.
            delay(SHELL_REVEAL_HOLD_DELAY)

            while (previewShellQueue.isNotEmpty()) {
                // Queue behavior: remove from the front one by one.
                previewShellQueue = previewShellQueue.drop(1)
                delay(SHELL_HIDE_STEP_DELAY)
            }

            showChamberPreview = false
        }
    }

    private fun playPumpPreview(ejectedShell: ShellType) {
        chamberPreviewJob?.cancel()
        chamberPreviewJob = viewModelScope.launch {
            shellLoaderMode = ShellLoaderMode.PUMPING
            showChamberPreview = true
            previewShellQueue = listOf(ejectedShell)
            delay(PUMP_HOLD_DELAY)
            previewShellQueue = emptyList()
            delay(SHELL_HIDE_STEP_DELAY)
            showChamberPreview = false
        }
    }
}
