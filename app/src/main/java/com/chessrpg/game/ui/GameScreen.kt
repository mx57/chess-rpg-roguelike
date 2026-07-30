package com.chessrpg.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.chessrpg.game.domain.GameState
import com.chessrpg.game.domain.Piece
import com.chessrpg.game.domain.PieceType
import com.chessrpg.game.domain.Position

@Composable
fun GameScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    val validMoves by viewModel.validMoves.collectAsState()
    val selectedPos by viewModel.selectedPosition.collectAsState()

    LaunchedEffect(Unit) {
        if (gameState == null) {
            viewModel.startNewGame()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (gameState != null) {
            GameHeader(gameState!!)
            Spacer(modifier = Modifier.height(16.dp))
            ChessBoard(
                gameState = gameState!!,
                validMoves = validMoves,
                selectedPos = selectedPos,
                onCellClicked = viewModel::onCellClicked
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (gameState!!.isGameOver) {
                Text(
                    text = "GAME OVER",
                    color = Color.Red,
                    style = MaterialTheme.typography.displayMedium
                )
                Button(onClick = { viewModel.startNewGame() }) {
                    Text("Restart")
                }
            } else {
                 PlayerStats(gameState!!.player)
            }
        }
    }
}

@Composable
fun GameHeader(gameState: GameState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Floor: ${gameState.floor}", color = MaterialTheme.colorScheme.tertiary)
        Text("Turn: ${gameState.turn}", color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun PlayerStats(player: Piece) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("HP: ${player.stats.currentHp} / ${player.stats.maxHp}", color = Color.Green, fontWeight = FontWeight.Bold)
        Text("ATK: ${player.stats.attack} | DEF: ${player.stats.defense} | SPD: ${player.stats.speed}", color = Color.White)
    }
}

@Composable
fun ChessBoard(
    gameState: GameState,
    validMoves: List<Position>,
    selectedPos: Position?,
    onCellClicked: (Position) -> Unit
) {
    val boardSize = 8
    val cellSize = 40.dp

    Box(
        modifier = Modifier
            .size(cellSize * boardSize)
            .background(Color.DarkGray)
    ) {
        Column {
            for (y in 0 until boardSize) {
                Row {
                    for (x in 0 until boardSize) {
                        val isLight = (x + y) % 2 == 0
                        val color = if (isLight) Color(0xFF333333) else Color(0xFF222222)

                        val pos = Position(x, y)
                        val isValidMove = validMoves.contains(pos)
                        val isSelected = selectedPos == pos

                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .background(color)
                                .clickable { onCellClicked(pos) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isValidMove) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = Color.Green,
                                        radius = size.minDimension / 4,
                                        alpha = 0.5f
                                    )
                                }
                            }
                            if (isSelected) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(
                                        color = Color.Yellow,
                                        style = Stroke(width = 4f)
                                    )
                                }
                            }

                            // Draw Pieces
                            val piece = if (gameState.player.position == pos) gameState.player
                                else gameState.enemies.find { it.position == pos && it.isAlive }

                            if (piece != null) {
                                PieceView(piece)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PieceView(piece: Piece) {
    val symbol = when (piece.type) {
        PieceType.PAWN -> "♙"
        PieceType.KNIGHT -> "♘"
        PieceType.BISHOP -> "♗"
        PieceType.ROOK -> "♖"
        PieceType.QUEEN -> "♕"
        PieceType.KING -> "♔"
    }

    val color = if (piece.isPlayer) MaterialTheme.colorScheme.primary else Color.Red

    Text(
        text = symbol,
        color = color,
        style = MaterialTheme.typography.headlineMedium
    )
}
