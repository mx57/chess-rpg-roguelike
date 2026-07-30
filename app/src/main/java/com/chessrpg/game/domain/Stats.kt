package com.chessrpg.game.domain

data class Stats(
    val maxHp: Int,
    var currentHp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int
)
