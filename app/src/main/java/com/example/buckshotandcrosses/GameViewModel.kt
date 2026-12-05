package com.example.buckshotandcrosses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.buckshotandcrosses.game.GameState
import com.example.buckshotandcrosses.game.ShellType
import com.example.buckshotandcrosses.game.buildSortedShellPreview
import com.example.buckshotandcrosses.game.generateShells
import com.example.buckshotandcrosses.game.resolveShot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val INITIAL_PREVIEW_DELAY = 500.milliseconds
private val ROUND_RESET_DELAY = 500.milliseconds
private val SHELL_REVEAL_STEP_DELAY = 320.milliseconds
private val SHELL_REVEAL_HOLD_DELAY = 900.milliseconds
private val SHELL_HIDE_STEP_DELAY = 260.milliseconds

class GameViewModel : ViewModel() {
    var state by mutableStateOf(GameState(shells = generateShells()))
        private set

    var previewShellQueue by mutableStateOf(emptyList<ShellType>())
        private set

    var showChamberPreview by mutableStateOf(false)
        private set

    private var chamberPreviewJob: Job? = null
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

        // TODO(dealer): trigger dealer turn after user shot resolves.
    }

    private fun startNewRound() {
        val nextShells = generateShells()
        state = GameState(shells = nextShells)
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
}
