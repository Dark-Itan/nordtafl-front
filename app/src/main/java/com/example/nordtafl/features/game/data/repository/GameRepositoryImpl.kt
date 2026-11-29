package com.example.nordtafl.features.game.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.game.data.datasource.GameRemoteDataSource
import com.example.nordtafl.features.game.domain.model.GameState
import com.example.nordtafl.features.game.domain.model.MoveData
import com.example.nordtafl.features.game.domain.model.MoveResult
import com.example.nordtafl.features.game.domain.repository.GameRepository
import retrofit2.HttpException

class GameRepositoryImpl(
    private val remoteDataSource: GameRemoteDataSource,
    private val tokenManager: TokenManager
) : GameRepository {

    override suspend fun getGameState(gameId: String): GameState {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")

        val response = remoteDataSource.getGameById(token, gameId)
        val data = response.data

        return GameState(
            id = data.id,
            jugadorDefensor = data.jugadorDefensor,
            jugadorAtacante = data.jugadorAtacante,
            estado = data.estado,
            turnoActual = data.turnoActual,
            tableroTamano = data.tableroTamano,
            tablero = data.tablero ?: emptyList()
        )
    }

    override suspend fun makeMove(gameId: String, origen: String, destino: String): MoveResult {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")

        return try {
            val response = remoteDataSource.makeMove(token, gameId, origen, destino)
            val data = response.data

            // Logs de verificación
            android.util.Log.d("GAME_DEBUG", "API_RESPONSE: data.estado=${data.estado}")
            android.util.Log.d("GAME_DEBUG", "API_RESPONSE: data.ganador=${data.ganador}")
            android.util.Log.d("GAME_DEBUG", "API_RESPONSE: data.turnoActual=${data.turnoActual}")

            MoveResult(
                playerMove = MoveData(
                    id = data.id,
                    numeroMovimiento = data.numeroMovimiento,
                    bando = data.bando,
                    origen = data.origen,
                    destino = data.destino
                ),
                botMove = data.botMove?.let {
                    MoveData(
                        id = "",
                        numeroMovimiento = 0,
                        bando = "atacante",
                        origen = it.origen,
                        destino = it.destino
                    )
                },
                tablero = data.tablero ?: emptyList(),
                estado = data.estado ?: "en_curso",        // ← Ahora compila perfecto
                ganador = data.ganador,                    // ← Ahora compila perfecto
                turnoActual = data.turnoActual ?: "defensor" // ← Ahora compila perfecto
            )
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val mensaje = if (errorBody != null && errorBody.contains("\"detail\"")) {
                errorBody.substringAfter("\"detail\":\"").substringBefore("\"")
            } else {
                "Movimiento inválido"
            }
            throw Exception(mensaje)
        } catch (e: java.net.SocketTimeoutException) {
            throw Exception("El servidor tardó demasiado en responder. Intenta de nuevo.")
        } catch (e: java.io.IOException) {
            throw Exception("No se pudo conectar al servidor. Verifica tu conexión a internet.")
        } catch (e: Exception) {
            throw Exception("Ocurrió un error inesperado. Intenta de nuevo.")
        }
    }
}