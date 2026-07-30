package com.chessrpg.game.engine

import com.chessrpg.game.domain.Piece
import com.chessrpg.game.domain.PieceType
import com.chessrpg.game.domain.Position
import kotlin.math.abs

object MoveCalculator {

    fun getValidMoves(piece: Piece, boardSize: Int, allPieces: List<Piece>): List<Position> {
        val moves = mutableListOf<Position>()
        val x = piece.position.x
        val y = piece.position.y

        when (piece.type) {
            PieceType.PAWN -> {
                // Simplified pawn movement: only forward
                val direction = if (piece.isPlayer) -1 else 1
                if (isValid(x, y + direction, boardSize)) {
                    val target = Position(x, y + direction)
                    if (allPieces.none { it.position == target }) {
                        moves.add(target)
                    }
                }
                // Captures
                listOf(x - 1, x + 1).forEach { attackX ->
                    if (isValid(attackX, y + direction, boardSize)) {
                        val target = Position(attackX, y + direction)
                        val enemy = allPieces.find { it.position == target && it.isPlayer != piece.isPlayer }
                        if (enemy != null) moves.add(target)
                    }
                }
            }
            PieceType.KNIGHT -> {
                val knightMoves = listOf(
                    Position(x - 1, y - 2), Position(x + 1, y - 2),
                    Position(x - 2, y - 1), Position(x + 2, y - 1),
                    Position(x - 2, y + 1), Position(x + 2, y + 1),
                    Position(x - 1, y + 2), Position(x + 1, y + 2)
                )
                moves.addAll(filterValidMoves(piece, knightMoves, boardSize, allPieces))
            }
            PieceType.BISHOP -> moves.addAll(getSlidingMoves(piece, boardSize, allPieces, listOf(Pair(-1, -1), Pair(-1, 1), Pair(1, -1), Pair(1, 1))))
            PieceType.ROOK -> moves.addAll(getSlidingMoves(piece, boardSize, allPieces, listOf(Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1))))
            PieceType.QUEEN -> {
                moves.addAll(getSlidingMoves(piece, boardSize, allPieces, listOf(Pair(-1, -1), Pair(-1, 1), Pair(1, -1), Pair(1, 1))))
                moves.addAll(getSlidingMoves(piece, boardSize, allPieces, listOf(Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1))))
            }
            PieceType.KING -> {
                val kingMoves = mutableListOf<Position>()
                for (dx in -1..1) {
                    for (dy in -1..1) {
                        if (dx != 0 || dy != 0) {
                            kingMoves.add(Position(x + dx, y + dy))
                        }
                    }
                }
                moves.addAll(filterValidMoves(piece, kingMoves, boardSize, allPieces))
            }
        }
        return moves
    }

    private fun getSlidingMoves(piece: Piece, boardSize: Int, allPieces: List<Piece>, directions: List<Pair<Int, Int>>): List<Position> {
        val moves = mutableListOf<Position>()
        for ((dx, dy) in directions) {
            var currX = piece.position.x + dx
            var currY = piece.position.y + dy
            while (isValid(currX, currY, boardSize)) {
                val pos = Position(currX, currY)
                val targetPiece = allPieces.find { it.position == pos }
                if (targetPiece == null) {
                    moves.add(pos)
                } else {
                    if (targetPiece.isPlayer != piece.isPlayer) {
                        moves.add(pos) // Can capture
                    }
                    break // Blocked by piece
                }
                currX += dx
                currY += dy
            }
        }
        return moves
    }

    private fun filterValidMoves(piece: Piece, moves: List<Position>, boardSize: Int, allPieces: List<Piece>): List<Position> {
        return moves.filter { pos ->
            isValid(pos.x, pos.y, boardSize) &&
            allPieces.find { it.position == pos }?.isPlayer != piece.isPlayer
        }
    }

    private fun isValid(x: Int, y: Int, boardSize: Int): Boolean {
        return x in 0 until boardSize && y in 0 until boardSize
    }
}
