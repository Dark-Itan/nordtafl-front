package com.example.nordtafl.features.game.data.datasource

import com.example.nordtafl.features.game.data.model.GameResponseData
import com.example.nordtafl.features.game.data.model.MoveRequest
import com.example.nordtafl.features.game.data.model.MoveResponseData
import com.example.nordtafl.features.game.data.remote.GameApiService

class GameRemoteDataSource(
    private val gameApiService: GameApiService
) {

    suspend fun getGameById(token: String, gameId: String): GameResponseData {
        return gameApiService.getGameById("Bearer $token", gameId)
    }

    suspend fun makeMove(token: String, gameId: String, origen: String, destino: String): MoveResponseData {
        return gameApiService.makeMove("Bearer $token", gameId, MoveRequest(origen, destino))
    }
}