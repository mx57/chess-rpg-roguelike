package com.chessrpg.game.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerLevel: Int,
    val playerExp: Int,
    val currentFloor: Int,
    val maxHp: Int,
    val currentHp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val seed: Long,
    val isGameOver: Boolean
)
