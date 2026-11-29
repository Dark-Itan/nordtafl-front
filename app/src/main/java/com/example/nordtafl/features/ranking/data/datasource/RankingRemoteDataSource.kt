package com.example.nordtafl.features.ranking.data.datasource

import com.example.nordtafl.features.ranking.data.model.RankingResponse
import com.example.nordtafl.features.ranking.data.remote.RankingApiService

class RankingRemoteDataSource(
    private val apiService: RankingApiService
) {

    suspend fun getRanking(bearerToken: String, limit: Int): RankingResponse {
        return apiService.getRanking(bearerToken, limit)
    }
}