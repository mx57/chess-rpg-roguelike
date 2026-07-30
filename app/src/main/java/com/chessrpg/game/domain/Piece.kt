package com.chessrpg.game.domain

data class Piece(
    val id: String,
    val type: PieceType,
    val isPlayer: Boolean,
    var position: Position,
    var stats: Stats
) {
    val isAlive: Boolean
        get() = stats.currentHp > 0
}
