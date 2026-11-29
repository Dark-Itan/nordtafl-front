package com.example.nordtafl.features.game.domain.repository

import com.example.nordtafl.features.game.domain.model.GameState
import com.example.nordtafl.features.game.domain.model.MoveResult

interface GameRepository {
    suspend fun getGameState(gameId: String): GameState
    suspend fun makeMove(gameId: String, origen: String, destino: String): MoveResult
}