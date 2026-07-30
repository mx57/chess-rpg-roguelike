package com.chessrpg.game.engine

import com.chessrpg.game.domain.Piece
import com.chessrpg.game.domain.Position

class AIController {
    // Returns mapping of enemy piece ID to their next chosen position
    fun calculateEnemyMoves(enemies: List<Piece>, player: Piece, allPieces: List<Piece>, boardSize: Int): Map<String, Position> {
        val moves = mutableMapOf<String, Position>()

        // Simple AI: Move towards player or attack if possible
        for (enemy in enemies) {
            if (!enemy.isAlive) continue

            val validMoves = MoveCalculator.getValidMoves(enemy, boardSize, allPieces)
            if (validMoves.isEmpty()) continue

            // Check if can attack player
            val attackMove = validMoves.find { it == player.position }
            if (attackMove != null) {
                moves[enemy.id] = attackMove
                continue
            }

            // Move closer to player (minimize distance)
            val bestMove = validMoves.minByOrNull { pos ->
                distance(pos, player.position)
            }

            if (bestMove != null) {
                moves[enemy.id] = bestMove
            }
        }

        return moves
    }

    private fun distance(p1: Position, p2: Position): Int {
        // Manhattan distance approximation
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y)
    }
}
