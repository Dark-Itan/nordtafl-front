package com.example.nordtafl.features.ranking.data.remote

import com.example.nordtafl.features.ranking.data.model.RankingResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface RankingApiService {

    @GET("api/v1/ranking")
    suspend fun getRanking(
        @Header("Authorization") bearerToken: String,
        @Query("limit") limit: Int = 10
    ): RankingResponse
}