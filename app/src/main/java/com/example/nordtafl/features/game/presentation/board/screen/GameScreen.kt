package com.example.nordtafl.features.game.presentation.board.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nordtafl.features.game.presentation.board.viewmodels.GameViewModel
import androidx.compose.ui.text.style.TextAlign

enum class PieceType { KING, DEFENDER, ATTACKER }

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onLeaveGame: () -> Unit = {},
    onNavigateToRanking: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAssistantOverlay by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showExitDialog = true
    }

    val boardLight = Color(0xFFF0D9B5)
    val boardDark = Color(0xFFB58863)

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado: no se cierra al tocar fuera */ },
            title = {
                Text(
                    text = "¿Abandonar la partida?",
                    color = Color(0xFFD4AF37),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Si sales ahora, perderás tu progreso en la partida actual. ¿Estás seguro?",
                    color = Color(0xFFE8EAF0)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onLeaveGame()
                }) {
                    Text(
                        text = "ABANDONAR",
                        color = Color(0xFFFF6B6B),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(
                        text = "CANCELAR",
                        color = Color(0xFF8A90A2)
                    )
                }
            },
            containerColor = Color(0xFF1A1D24),
            shape = RoundedCornerShape(12.dp)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0F1115)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header de estado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = { showExitDialog = true }) {
                Text("← ABANDONAR", color = Color(0xFFD4AF37))
            }
            Text(
                text = "TURNO: ${uiState.gameState?.turnoActual?.uppercase() ?: "CARGANDO"}",
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            IconButton(onClick = { showAssistantOverlay = !showAssistantOverlay }) {
                Text("🐉", fontSize = 24.sp)
            }
        }

        // TABLERO 11x11
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .background(boardDark, RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFF2A2F3D), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0 until 11) {
                    Row(modifier = Modifier.weight(1f)) {
                        for (col in 0 until 11) {
                            val isCorner = (row == 0 || row == 10) && (col == 0 || col == 10)
                            val isThrone = row == 5 && col == 5
                            val isSelected = uiState.selectedTile == Pair(row, col)

                            val index = row * 11 + col
                            val pieceString = uiState.gameState?.tablero?.getOrNull(index) ?: "VACIO"

                            val piece = when (pieceString) {
                                "REY" -> PieceType.KING
                                "DEFENSOR" -> PieceType.DEFENDER
                                "ATACANTE" -> PieceType.ATTACKER
                                else -> null
                            }

                            val tileColor = if ((row + col) % 2 == 0) boardLight else boardDark

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, Color.Black.copy(alpha = 0.2f))
                                    .background(
                                        when {
                                            isSelected -> Color(0xFFD4AF37).copy(alpha = 0.5f)
                                            isCorner || isThrone -> tileColor.copy(alpha = 0.8f)
                                            else -> tileColor
                                        }
                                    )
                                    .clickable { viewModel.onTileClick(row, col) },
                                contentAlignment = Alignment.Center
                            ) {
                                when (piece) {
                                    PieceType.KING -> Text(
                                        text = "👑",
                                        fontSize = 22.sp,
                                        modifier = Modifier
                                            .background(Color(0xFFD4AF37).copy(alpha = 0.3f), CircleShape)
                                            .padding(2.dp)
                                    )
                                    PieceType.DEFENDER -> Text(text = "🛡️", fontSize = 18.sp)
                                    PieceType.ATTACKER -> Text(text = "⚔️", fontSize = 18.sp)
                                    null -> if (isCorner) Text("ᛉ", color = boardDark, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Altura fija para el mensaje de error
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp) // Altura suficiente para 3 líneas de texto
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 3, // Permitir hasta 3 líneas
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }

        // ASISTENTE
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1D24)),
            border = ButtonDefaults.outlinedButtonBorder.copy(brush = SolidColor(Color(0xFFD4AF37))),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💡CONSEJO DEL ASISTENTE", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (uiState.selectedTile != null)
                        "Has seleccionado la casilla (${uiState.selectedTile?.first}, ${uiState.selectedTile?.second}). Elige una casilla vacía para moverte."
                    else
                        "Selecciona una ficha para moverla. El sistema validará si el movimiento es legal.",
                    color = Color(0xFFE8EAF0),
                    fontSize = 13.sp
                )
            }
        }
    }

    // DIÁLOGO DE FIN DE JUEGO
    if (uiState.gameOverMessage != null) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado: no se cierra al tocar fuera */ },
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚔️ FIN DE LA BATALLA ⚔️",
                        color = Color(0xFFD4AF37),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.gameOverMessage!!,
                        color = Color(0xFFE8EAF0),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetGameOver()
                        onNavigateToRanking()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4AF37),
                        contentColor = Color(0xFF0F1115)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "VER RANKING",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.resetGameOver()
                        onLeaveGame()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "VOLVER AL LOBBY",
                        color = Color(0xFF8A90A2),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            },
            containerColor = Color(0xFF1A1D24),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.border(2.dp, Color(0xFFD4AF37).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        )
    }
}