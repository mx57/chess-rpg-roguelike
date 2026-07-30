package com.chessrpg.game.domain

data class GameState(
    val player: Piece,
    var enemies: List<Piece>,
    val floor: Int,
    val seed: Long,
    val isGameOver: Boolean = false,
    val turn: Int = 0
)
