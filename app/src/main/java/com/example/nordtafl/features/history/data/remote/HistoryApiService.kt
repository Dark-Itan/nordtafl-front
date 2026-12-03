package com.example.nordtafl.features.history.data.remote

import com.example.nordtafl.features.history.data.model.HistoryResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface HistoryApiService {

    @GET("api/v1/games/history")
    suspend fun getGameHistory(
        @Header("Authorization") bearerToken: String,
        @Query("limit") limit: Int = 20
    ): HistoryResponse
}
