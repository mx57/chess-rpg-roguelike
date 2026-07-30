package com.chessrpg.game.domain

import com.chessrpg.game.engine.AIController
import com.chessrpg.game.engine.MoveCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameEngine @Inject constructor() {

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val aiController = AIController()
    val boardSize = 8

    fun startNewGame(seed: Long) {
        val player = Piece(
            id = "player",
            type = PieceType.KING,
            isPlayer = true,
            position = Position(boardSize / 2, boardSize - 1),
            stats = Stats(maxHp = 50, currentHp = 50, attack = 10, defense = 5, speed = 5)
        )
        val floor = 1
        val enemies = LevelGenerator.generateEnemies(floor, boardSize, seed)

        _gameState.value = GameState(
            player = player,
            enemies = enemies,
            floor = floor,
            seed = seed
        )
    }

    fun getValidMovesForPlayer(): List<Position> {
        val state = _gameState.value ?: return emptyList()
        if (state.isGameOver) return emptyList()
        val allPieces = listOf(state.player) + state.enemies.filter { it.isAlive }
        return MoveCalculator.getValidMoves(state.player, boardSize, allPieces)
    }

    fun processPlayerMove(targetPosition: Position) {
        val state = _gameState.value ?: return
        if (state.isGameOver) return

        val currentState = state.copy() // Create copy to mutate safely for StateFlow
        val allPieces = listOf(currentState.player) + currentState.enemies.filter { it.isAlive }

        // Handle attack or move
        val targetEnemy = currentState.enemies.find { it.position == targetPosition && it.isAlive }
        if (targetEnemy != null) {
            CombatManager.attack(currentState.player, targetEnemy)
            if (!targetEnemy.isAlive) {
                 currentState.player.position = targetPosition
            }
        } else {
            currentState.player.position = targetPosition
        }

        // Check level completion
        if (currentState.enemies.none { it.isAlive }) {
            advanceFloor(currentState)
            return
        }

        processEnemyTurn(currentState)

        // Check game over
        if (!currentState.player.isAlive) {
            _gameState.value = currentState.copy(isGameOver = true)
        } else {
             _gameState.value = currentState.copy(turn = currentState.turn + 1)
        }
    }

    private fun processEnemyTurn(state: GameState) {
        val allPieces = listOf(state.player) + state.enemies.filter { it.isAlive }
        val enemyMoves = aiController.calculateEnemyMoves(state.enemies, state.player, allPieces, boardSize)

        for ((enemyId, targetPos) in enemyMoves) {
            val enemy = state.enemies.find { it.id == enemyId } ?: continue
            if (!enemy.isAlive) continue

            if (targetPos == state.player.position) {
                CombatManager.attack(enemy, state.player)
            } else {
                // simple clash check for other enemies is ignored for basic engine,
                // in real logic AI would avoid moving into another piece.
                enemy.position = targetPos
            }
        }
    }

    private fun advanceFloor(state: GameState) {
        val nextFloor = state.floor + 1
        // Heal player slightly
        state.player.stats.currentHp = Math.min(state.player.stats.maxHp, state.player.stats.currentHp + 10)
        state.player.position = Position(boardSize / 2, boardSize - 1)

        val newEnemies = LevelGenerator.generateEnemies(nextFloor, boardSize, state.seed)
        _gameState.value = state.copy(
            floor = nextFloor,
            enemies = newEnemies,
            turn = 0
        )
    }
}
