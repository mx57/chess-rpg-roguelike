package com.chessrpg.game.engine

import com.chessrpg.game.domain.GameState
import com.chessrpg.game.domain.Position

object Assistant {

    fun generateAdvice(gameState: GameState?): String {
        if (gameState == null) return "Добро пожаловать! Ожидание начала игры..."
        if (gameState.isGameOver) return "Игра окончена. Но смерть — это лишь начало нового пути!"

        val player = gameState.player
        val enemies = gameState.enemies.filter { it.isAlive }

        if (enemies.isEmpty()) {
            return "Этаж зачищен! Отличная работа."
        }

        val allPieces = listOf(player) + enemies
        val boardSize = 8 // Hardcoded for now based on GameEngine

        // 1. Check if player is under attack
        val threateningEnemies = enemies.filter { enemy ->
            val enemyMoves = MoveCalculator.getValidMoves(enemy, boardSize, allPieces)
            enemyMoves.contains(player.position)
        }

        if (threateningEnemies.isNotEmpty()) {
            if (player.stats.currentHp <= 20) {
                return "ВНИМАНИЕ! У вас мало здоровья, и враг может атаковать! Срочно отступайте!"
            }
            return "Осторожно! Враг угрожает вашей позиции. Защищайтесь или контратакуйте."
        }

        // 2. Check if player can attack a vulnerable enemy
        val playerMoves = MoveCalculator.getValidMoves(player, boardSize, allPieces)
        val vulnerableEnemies = enemies.filter { enemy ->
            playerMoves.contains(enemy.position)
        }

        if (vulnerableEnemies.isNotEmpty()) {
            return "Отличная возможность! Вы можете атаковать врага."
        }

        // 3. General advice
        if (player.stats.currentHp <= player.stats.maxHp / 2) {
            return "Вы ранены. Действуйте аккуратно и старайтесь избегать прямого столкновения с группами врагов."
        }

        return "Продумывайте свои ходы. Займите центр доски для лучшего контроля."
    }
}
