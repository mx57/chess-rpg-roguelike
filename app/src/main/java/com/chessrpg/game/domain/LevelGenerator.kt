package com.chessrpg.game.domain

import java.util.UUID
import kotlin.random.Random

object LevelGenerator {
    fun generateEnemies(floor: Int, boardSize: Int, seed: Long): List<Piece> {
        val random = Random(seed + floor)
        val enemies = mutableListOf<Piece>()
        val numEnemies = minOf(3 + floor / 2, 10)

        val enemyTypes = listOf(PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK)

        for (i in 0 until numEnemies) {
            val type = enemyTypes[random.nextInt(enemyTypes.size)]
            var pos: Position
            do {
                pos = Position(random.nextInt(boardSize), random.nextInt(boardSize / 2))
            } while (enemies.any { it.position == pos })

            // Scale stats by floor
            val baseHp = 10 + floor * 2
            val baseAtk = 2 + floor
            val baseDef = 1 + floor / 2

            enemies.add(
                Piece(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    isPlayer = false,
                    position = pos,
                    stats = Stats(
                        maxHp = baseHp,
                        currentHp = baseHp,
                        attack = baseAtk,
                        defense = baseDef,
                        speed = 1 + random.nextInt(3)
                    )
                )
            )
        }
        return enemies
    }
}
