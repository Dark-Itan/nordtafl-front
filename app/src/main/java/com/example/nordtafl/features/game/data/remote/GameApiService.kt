package com.example.nordtafl.features.game.data.remote

import com.example.nordtafl.features.game.data.model.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface GameApiService {

    @POST("api/v1/games/matchmaking")
    suspend fun findMatchmaking(@Header("Authorization") bearerToken: String): MatchmakingResponse

    @GET("api/v1/games/{gameId}")
    suspend fun getGameById(
        @Header("Authorization") bearerToken: String,
        @Path("gameId") gameId: String
    ): GameResponseData

    @POST("api/v1/games/{gameId}/move")
    suspend fun makeMove(
        @Header("Authorization") bearerToken: String,
        @Path("gameId") gameId: String,
        @Body request: MoveRequest
    ): MoveResponseData
}