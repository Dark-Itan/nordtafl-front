package com.example.nordtafl.features.game.presentation.board.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.features.game.domain.model.GameState
import com.example.nordtafl.features.game.domain.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val gameRepository: GameRepository,
    private val gameId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var isProcessingMove = false

    init { loadGameState() }

    fun loadGameState() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val game = gameRepository.getGameState(gameId)
                Log.d("GAME_DEBUG", "loadGameState: tablero=${game.tablero}")
                Log.d("GAME_DEBUG", "loadGameState: turnoActual=${game.turnoActual}")
                Log.d("GAME_DEBUG", "loadGameState: tableroTamano=${game.tableroTamano}")
                Log.d("GAME_DEBUG", "loadGameState: estado=${game.estado}")
                _uiState.update { it.copy(isLoading = false, gameState = game) }
            } catch (e: Exception) {
                Log.e("GAME_DEBUG", "loadGameState error: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Error al cargar la partida") }
            }
        }
    }

    fun onTileClick(row: Int, col: Int) {
        if (isProcessingMove || _uiState.value.isLoading) return

        val currentState = _uiState.value
        val gameState = currentState.gameState ?: return

        Log.d("GAME_DEBUG", "onTileClick: row=$row, col=$col")
        Log.d("GAME_DEBUG", "onTileClick: turnoActual=${gameState.turnoActual}")
        Log.d("GAME_DEBUG", "onTileClick: seleccionActual=${currentState.selectedTile}")

        // 1. Guard: Juego terminado
        if (gameState.estado.uppercase() == "FINALIZADA") {
            showError("La partida ya ha terminado.")
            return
        }

        // 2. Guard: Es tu turno? (asumiendo que eres el defensor)
        if (gameState.turnoActual.lowercase() != "defensor") {
            showError("Espera tu turno. El bot está moviendo.")
            return
        }

        val currentSelection = currentState.selectedTile
        val piece = getPieceAt(gameState, row, col)
        Log.d("GAME_DEBUG", "onTileClick: piezaEn($row,$col)=$piece")

        // 3. Si no hay selección, intentamos seleccionar
        if (currentSelection == null) {
            selectPiece(row, col, piece)
            return
        }

        // 4. Si hay selección, intentamos mover
        val (origenRow, origenCol) = currentSelection

        // Guard: Deseleccionar si toca la misma casilla
        if (origenRow == row && origenCol == col) {
            clearSelection()
            return
        }

        // Validaciones de movimiento
        if (!isValidMove(origenRow, origenCol, row, col, piece)) return

        val origen = "$origenRow,$origenCol"
        val destino = "$row,$col"
        makeMove(origen, destino)
    }

    private fun selectPiece(row: Int, col: Int, piece: String) {
        when (piece) {
            "REY", "DEFENSOR" -> {
                Log.d("GAME_DEBUG", "selectPiece: seleccionando ($row,$col) = $piece")
                _uiState.update { it.copy(selectedTile = Pair(row, col), errorMessage = null) }
            }
            "ATACANTE" -> showError("Solo puedes mover el Rey y los Defensores.")
            else -> showError("Selecciona una pieza tuya para moverla.")
        }
    }

    private fun isValidMove(origenRow: Int, origenCol: Int, destRow: Int, destCol: Int, destPiece: String): Boolean {
        if (origenRow != destRow && origenCol != destCol) {
            showError("Las fichas solo se mueven en línea recta (horizontal o vertical).")
            return false
        }
        if (destPiece == "REY" || destPiece == "DEFENSOR") {
            showError("No puedes mover a una casilla ocupada por tu propia pieza.")
            return false
        }
        return true
    }

    private fun makeMove(origen: String, destino: String) {
        isProcessingMove = true
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        Log.d("GAME_DEBUG", "makeMove: origen=$origen, destino=$destino")

        viewModelScope.launch {
            try {
                val result = gameRepository.makeMove(gameId, origen, destino)
                Log.d("GAME_DEBUG", "makeMove: result.tablero=${result.tablero}")
                Log.d("GAME_DEBUG", "makeMove: result.turnoActual=${result.turnoActual}")
                Log.d("GAME_DEBUG", "makeMove: result.estado=${result.estado}")
                Log.d("GAME_DEBUG", "makeMove: result.botMove=${result.botMove}")

                val currentGameState = _uiState.value.gameState

                // 1. Actualizar el estado del juego con los datos del back
                val updatedGameState = currentGameState?.copy(
                    tablero = result.tablero,
                    turnoActual = result.turnoActual,
                    estado = result.estado
                )

                // 2. Determinar el mensaje de fin de juego
                val gameOverMessage = if (result.estado.uppercase() == "FINALIZADA") {
                    if (result.ganador == currentGameState?.jugadorDefensor) {
                        "¡Ganaste! El rey escapó."
                    } else {
                        "¡Perdiste! El rey fue capturado."
                    }
                } else null

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        gameState = updatedGameState,
                        selectedTile = null,
                        botMove = result.botMove,
                        errorMessage = null,
                        gameOverMessage = gameOverMessage
                    )
                }
            } catch (e: Exception) {
                Log.e("GAME_DEBUG", "makeMove error: ${e.message}", e)
                showError(e.message ?: "Error al mover")
            } finally {
                isProcessingMove = false
            }
        }
    }

    private fun getPieceAt(gameState: GameState, row: Int, col: Int): String {
        val index = row * gameState.tableroTamano + col
        return gameState.tablero.getOrNull(index) ?: "VACIO"
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message, selectedTile = null) }
    }

    private fun clearSelection() {
        _uiState.update { it.copy(selectedTile = null, errorMessage = null) }
    }

    fun resetGameOver() {
        _uiState.update { it.copy(gameOverMessage = null) }
    }
}