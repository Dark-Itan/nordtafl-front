package com.example.nordtafl.features.ranking.domain.repository

import com.example.nordtafl.features.ranking.domain.model.RankingEntry

interface RankingRepository {
    suspend fun getRanking(limit: Int = 10): Result<List<RankingEntry>>
}