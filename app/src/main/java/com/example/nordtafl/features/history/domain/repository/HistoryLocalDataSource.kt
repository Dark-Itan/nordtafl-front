package com.example.nordtafl.features.history.domain.repository

/**
 * Puerto de dominio para la persistencia local de partidas ocultadas.
 *
 * La implementación vive en Data (SharedPreferences). Dominio no conoce
 * Context ni SharedPreferences.
 */
interface HistoryLocalDataSource {

    suspend fun getDismissedIds(): Set<String>

    suspend fun saveDismissedId(id: String)
}
