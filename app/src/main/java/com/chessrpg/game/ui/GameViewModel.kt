package com.chessrpg.game.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessrpg.game.data.GameRepository
import com.chessrpg.game.domain.GameEngine
import com.chessrpg.game.domain.GameState
import com.chessrpg.game.domain.Position
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.chessrpg.game.engine.Assistant

@HiltViewModel
class GameViewModel @Inject constructor(
    private val engine: GameEngine,
    private val repository: GameRepository
) : ViewModel() {

    val gameState: StateFlow<GameState?> = engine.gameState
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _validMoves = MutableStateFlow<List<Position>>(emptyList())
    val validMoves: StateFlow<List<Position>> = _validMoves.asStateFlow()

    private val _selectedPosition = MutableStateFlow<Position?>(null)
    val selectedPosition: StateFlow<Position?> = _selectedPosition.asStateFlow()

    val assistantAdvice: StateFlow<String> = engine.gameState
        .map { Assistant.generateAdvice(it) }
        .stateIn(viewModelScope, SharingStarted.Lazily, "Ожидание...")

    fun startNewGame() {
        engine.startNewGame(System.currentTimeMillis())
        _selectedPosition.value = null
        _validMoves.value = emptyList()
    }

    fun onCellClicked(position: Position) {
        val currentGameState = gameState.value ?: return
        if (currentGameState.isGameOver) return

        if (position == currentGameState.player.position) {
             // Select player
             _selectedPosition.value = position
             _validMoves.value = engine.getValidMovesForPlayer()
        } else if (_validMoves.value.contains(position)) {
             // Move to valid square or attack
             engine.processPlayerMove(position)
             _selectedPosition.value = null
             _validMoves.value = emptyList()
        } else {
             // Deselect
             _selectedPosition.value = null
             _validMoves.value = emptyList()
        }
    }
}
