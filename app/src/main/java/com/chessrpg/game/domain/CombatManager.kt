package com.chessrpg.game.domain

import kotlin.math.max
import kotlin.random.Random

object CombatManager {
    fun calculateDamage(attacker: Piece, defender: Piece): Int {
        val baseDamage = max(1, attacker.stats.attack - defender.stats.defense)

        // Crit calculation (simple 10% chance for 1.5x damage)
        val isCrit = Random.nextFloat() < 0.1f
        var finalDamage = if (isCrit) (baseDamage * 1.5).toInt() else baseDamage

        // Speed check for dodge (simple formula based on speed diff)
        val dodgeChance = max(0f, (defender.stats.speed - attacker.stats.speed) * 0.05f)
        if (Random.nextFloat() < dodgeChance) {
            finalDamage = 0
        }

        return finalDamage
    }

    fun attack(attacker: Piece, defender: Piece): Int {
        val damage = calculateDamage(attacker, defender)
        defender.stats.currentHp = max(0, defender.stats.currentHp - damage)
        return damage
    }
}
