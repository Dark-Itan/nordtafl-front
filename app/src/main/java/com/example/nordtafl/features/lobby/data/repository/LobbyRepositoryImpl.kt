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
            return UserProfile(
                nombre = profileResponse.data.nombre,
                correo = profileResponse.data.correo,
                rol = profileResponse.data.rol,
                elo = statsResponse.data.elo,
                avatarUrl = profileResponse.data.avatarUrl
            )
        } catch (e: Exception) {
            throw Exception("No se pudo cargar el perfil: ${e.message}")
        }
    }

    override suspend fun findMatch(): MatchResult {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")
        return try {
            val response = remoteDataSource.findMatchmaking(token)
            MatchResult(gameId = response.data.id)
        } catch (e: Exception) {
            throw Exception("Error al buscar partida: ${e.message}")
        }
    }
}