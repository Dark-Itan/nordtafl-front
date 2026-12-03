package com.example.nordtafl.features.history.domain.repository

import com.example.nordtafl.features.history.domain.model.GameHistoryItem

/**
 * Contrato de dominio del historial de partidas.
 *
 * Cualquier fallo se devuelve como Result.failure con una excepción tipada;
 * nunca se convierte un error en una lista vacía.
 */
interface HistoryRepository {

    suspend fun getGameHistory(limit: Int = 20): Result<List<GameHistoryItem>>
}
