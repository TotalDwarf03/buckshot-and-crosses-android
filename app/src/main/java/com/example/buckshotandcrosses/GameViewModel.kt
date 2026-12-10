package com.example.buckshotandcrosses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.game.Turn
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
private val ANIMATION_POLL_DELAY = 16.milliseconds

class GameViewModel : ViewModel() {
    var state by mutableStateOf(GameState(shells = generateShells()))
        private set

    var previewShellQueue by mutableStateOf(emptyList<ShellType>())
        private set

    var showChamberPreview by mutableStateOf(false)
        private set

    var shellLoaderMode by mutableStateOf(ShellLoaderMode.CHAMBERING)
        private set

    private var chamberPreviewJob: Job? = null
    private var dealerTurnJob: Job? = null
    private var hasStartedInitialPreview = false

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

        if (resolution.isWin || resolution.isDraw) {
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
        if (showChamberPreview) return
        if (state.turn != Turn.PLAYER) return

        applyPump(currentTurn = Turn.PLAYER)
    }

    private fun scheduleDealerTurnAfterAnimations() {
        if (state.turn != Turn.DEALER) return

        dealerTurnJob?.cancel()
        dealerTurnJob = viewModelScope.launch {
            waitForAnimationsToFinish()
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
            turn = Turn.PLAYER,
        )

        if (dealerResolution.isWin || dealerResolution.isDraw) {
            viewModelScope.launch {
                delay(ROUND_RESET_DELAY)
                startNewRound()
            }
            return
        }

        if (shellsAfterDealer.isEmpty()) {
            reloadShells()
        }
    }

    private fun applyPump(currentTurn: Turn) {
        val pumpResolution = resolvePump(state.shells, currentTurn) ?: return

        state = state.copy(
            shells = pumpResolution.remainingShells,
            turn = pumpResolution.nextTurn,
        )

        playPumpPreview(pumpResolution.ejectedShell)

        if (pumpResolution.remainingShells.isEmpty()) {
            scheduleReloadAfterAnimations(pumpResolution.nextTurn)
            return
        }

        if (pumpResolution.nextTurn == Turn.DEALER) {
            scheduleDealerTurnAfterAnimations()
        }
    }

    private fun scheduleReloadAfterAnimations(nextTurn: Turn) {
        dealerTurnJob?.cancel()
        dealerTurnJob = viewModelScope.launch {
            waitForAnimationsToFinish()
            reloadShells()

            if (nextTurn == Turn.DEALER) {
                waitForAnimationsToFinish()
                applyDealerTurn()
            }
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
