package com.chessrpg.game.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val gameDao: GameDao
) {
    val gameState: Flow<GameStateEntity?> = gameDao.getLatestGameState()

    suspend fun saveGameState(gameState: GameStateEntity) {
        gameDao.saveGameState(gameState)
    }

    suspend fun clearGameState() {
        gameDao.clearGameState()
    }
}
