package com.chessrpg.game.di

import android.content.Context
import androidx.room.Room
import com.chessrpg.game.data.AppDatabase
import com.chessrpg.game.data.GameDao
import com.chessrpg.game.data.GameRepository
import com.chessrpg.game.domain.GameEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "chess_rpg_db"
        ).build()
    }

    @Provides
    fun provideGameDao(database: AppDatabase): GameDao {
        return database.gameDao()
    }

    @Provides
    @Singleton
    fun provideGameRepository(gameDao: GameDao): GameRepository {
        return GameRepository(gameDao)
    }

    @Provides
    @Singleton
    fun provideGameEngine(): GameEngine {
        return GameEngine()
    }
}
