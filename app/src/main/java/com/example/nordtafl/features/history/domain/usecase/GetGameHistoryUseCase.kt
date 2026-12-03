package com.example.nordtafl.features.history.domain.usecase

import com.example.nordtafl.features.history.domain.model.GameHistoryItem
import com.example.nordtafl.features.history.domain.repository.HistoryRepository

/**
 * Caso de uso: obtener el historial de partidas del usuario autenticado.
 */
interface GetGameHistoryUseCase {
    suspend operator fun invoke(limit: Int = 20): Result<List<GameHistoryItem>>
}

class GetGameHistoryUseCaseImpl(
    private val repository: HistoryRepository
) : GetGameHistoryUseCase {

    override suspend fun invoke(limit: Int): Result<List<GameHistoryItem>> =
        repository.getGameHistory(limit)
}
