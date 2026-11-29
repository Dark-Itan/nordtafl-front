package com.example.nordtafl.features.game.presentation.board.viewmodels

import com.example.nordtafl.features.game.domain.model.GameState
import com.example.nordtafl.features.game.domain.model.MoveData

data class GameUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val gameState: GameState? = null,
    val selectedTile: Pair<Int, Int>? = null,
    val botMove: MoveData? = null,
    val gameOverMessage: String? = null
)