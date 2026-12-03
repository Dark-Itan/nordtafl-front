package com.example.nordtafl.features.history.data.repository

import com.example.nordtafl.core.security.SessionPreferences
import com.example.nordtafl.features.history.data.datasource.HistoryRemoteDataSource
import com.example.nordtafl.features.history.domain.model.GameHistoryItem
import com.example.nordtafl.features.history.domain.model.MatchResult
import com.example.nordtafl.features.history.domain.repository.HistoryLocalDataSource
import com.example.nordtafl.features.history.domain.repository.HistoryRepository
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import com.example.nordtafl.features.profile.domain.exception.toProfileException
import kotlinx.coroutines.CancellationException

/**
 * Implementación del contrato de dominio del historial.
 *
 * Responsabilidades:
 *  - Obtener el token de sesión (infraestructura confinada a Data).
 *  - Traducir DTO -> dominio manejando nulos con defaults (AGENTS.md §5).
 *  - Convertir cualquier fallo en Result.failure(ProfileException tipada).
 */
class HistoryRepositoryImpl(
    private val remoteDataSource: HistoryRemoteDataSource,
    private val localDataSource: HistoryLocalDataSource,
    private val preferences: SessionPreferences
) : HistoryRepository {

    override suspend fun getGameHistory(limit: Int): Result<List<GameHistoryItem>> = execute {
        val token = preferences.getAccessToken() ?: throw ProfileException.SessionExpired()

        val response = remoteDataSource.getGameHistory(token, limit)
        if (!response.success) {
            throw ProfileException.Unexpected("No se pudo obtener el historial de partidas")
        }

        val dismissedIds = localDataSource.getDismissedIds()

        response.data.orEmpty()
            .filterNot { dto -> dto.id.orEmpty() in dismissedIds }
            .map { dto ->
                GameHistoryItem(
                    id = dto.id.orEmpty(),
                    opponentName = dto.oponenteNombre.orEmpty(),
                    result = MatchResult.fromApi(dto.resultado),
                    date = dto.fecha.orEmpty()
                )
            }
    }

    /**
     * Clasifica cualquier error en ProfileException y lo devuelve como Result.failure.
     * CancellationException se relanza: nunca debe convertirse en un error de dominio.
     */
    private suspend fun <T> execute(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e.toProfileException())
        }
}
