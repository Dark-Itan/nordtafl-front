package com.example.nordtafl.features.ranking.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.ranking.data.datasource.RankingRemoteDataSource
import com.example.nordtafl.features.ranking.domain.model.RankingEntry
import com.example.nordtafl.features.ranking.domain.repository.RankingRepository

class RankingRepositoryImpl(
    private val remoteDataSource: RankingRemoteDataSource,
    private val tokenManager: TokenManager
) : RankingRepository {

    override suspend fun getRanking(limit: Int): Result<List<RankingEntry>> {
        return try {
            val token = tokenManager.getAccessToken()
                ?: return Result.failure(Exception("No hay sesión activa"))

            val response = remoteDataSource.getRanking("Bearer $token", limit)
            if (response.success) {
                Result.success(
                    response.data.map { dto ->
                        RankingEntry(
                            rank = dto.rank,
                            userId = dto.userId,
                            nombre = dto.nombre,
                            elo = dto.elo,
                            avatarUrl = dto.avatarUrl
                        )
                    }
                )
            } else {
                Result.failure(Exception("No se pudo obtener el ranking"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.message}"))
        }
    }
}