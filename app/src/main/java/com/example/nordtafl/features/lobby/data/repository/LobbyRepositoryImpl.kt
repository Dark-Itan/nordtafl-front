package com.example.nordtafl.features.lobby.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.lobby.data.datasource.LobbyRemoteDataSource
import com.example.nordtafl.features.lobby.domain.repository.LobbyRepository
import com.example.nordtafl.features.lobby.domain.repository.UserProfile
import com.example.nordtafl.features.lobby.domain.repository.MatchResult

class LobbyRepositoryImpl(
    private val remoteDataSource: LobbyRemoteDataSource,
    private val tokenManager: TokenManager
) : LobbyRepository {

    override suspend fun getUserProfile(): UserProfile {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")
        try {
            val profileResponse = remoteDataSource.getUserProfile(token)
            val statsResponse = remoteDataSource.getUserStats(token)
            val profile = profileResponse.data
            return UserProfile(
                nombre = profile?.nombre.orEmpty(),
                correo = profile?.correo.orEmpty(),
                rol = profile?.rol.orEmpty(),
                elo = statsResponse.data.elo,
                avatarUrl = profile?.avatarUrl
            )
        } catch (e: Exception) {
            throw Exception("No se pudo cargar el perfil: ${e.message}")
        }
    }

    override suspend fun findMatch(): MatchResult {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")
        return try {
            val response = remoteDataSource.findMatchmaking(token)
            // Coincidimos con la estructura del backend: data.game.id
            MatchResult(gameId = response.data.game.id)
        } catch (e: Exception) {
            throw Exception("Error al buscar partida: ${e.message}")
        }
    }
}