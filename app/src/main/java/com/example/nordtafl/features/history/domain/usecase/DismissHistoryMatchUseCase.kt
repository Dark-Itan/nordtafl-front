package com.example.nordtafl.features.history.domain.usecase

import com.example.nordtafl.features.history.domain.repository.HistoryLocalDataSource
import com.example.nordtafl.features.profile.domain.exception.toProfileException
import kotlinx.coroutines.CancellationException

/**
 * Caso de uso: persistir localmente una partida que el usuario ha ocultado.
 *
 * El ViewModel llama a este UseCase; nunca conoce SharedPreferences ni Context.
 */
interface DismissHistoryMatchUseCase {
    suspend operator fun invoke(id: String): Result<Unit>
}

class DismissHistoryMatchUseCaseImpl(
    private val localDataSource: HistoryLocalDataSource
) : DismissHistoryMatchUseCase {

    override suspend fun invoke(id: String): Result<Unit> =
        try {
            localDataSource.saveDismissedId(id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e.toProfileException())
        }
}
