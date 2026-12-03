package com.example.nordtafl.features.history.data.datasource

import com.example.nordtafl.core.network.ApiErrorResponse
import com.example.nordtafl.core.network.ApiException
import com.example.nordtafl.features.history.data.model.HistoryResponse
import com.example.nordtafl.features.history.data.remote.HistoryApiService
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import com.google.gson.Gson
import retrofit2.HttpException

/**
 * DataSource remoto del historial.
 *
 * Contrato de errores (AGENTS.md §3):
 *  - HttpException 401 -> ProfileException.SessionExpired (token inválido).
 *  - Otro HttpException -> ApiException con el `detail` real del backend.
 *  - Cualquier otro error (IOException...) se propaga al repositorio.
 */
class HistoryRemoteDataSource(
    private val historyApiService: HistoryApiService
) {

    private val gson = Gson()

    suspend fun getGameHistory(token: String, limit: Int): HistoryResponse =
        try {
            historyApiService.getGameHistory("Bearer $token", limit)
        } catch (e: HttpException) {
            if (e.code() == 401) throw ProfileException.SessionExpired()
            throw e.toApiException()
        }

    private fun HttpException.toApiException(): ApiException {
        val errorBody = response()?.errorBody()?.string()
        return try {
            val apiError = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            ApiException(apiError.detail, apiError.code)
        } catch (ex: Exception) {
            ApiException("Error inesperado en el servidor")
        }
    }
}
