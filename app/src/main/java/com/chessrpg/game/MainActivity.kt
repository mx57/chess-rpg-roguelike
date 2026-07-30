package com.chessrpg.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import com.chessrpg.game.ui.GameScreen
import com.chessrpg.game.ui.MainMenuScreen
import com.chessrpg.game.ui.Screen
import com.chessrpg.game.ui.theme.ChessRPGTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChessRPGTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = Screen.MainMenu.route) {
                        composable(Screen.MainMenu.route) {
                            MainMenuScreen(navController)
                        }
                        composable(Screen.Game.route) {
                            GameScreen(navController)
                        }
                    }
                }
            }
        }
    }
}
