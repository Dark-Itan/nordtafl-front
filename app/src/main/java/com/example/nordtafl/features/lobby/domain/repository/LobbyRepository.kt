package com.example.nordtafl.features.lobby.domain.repository

data class UserProfile(
    val nombre: String,
    val correo: String,
    val rol: String,
    val elo: Int,
    val avatarUrl: String? = null
)

data class MatchResult(
    val gameId: String?
)

interface LobbyRepository {
    suspend fun getUserProfile(): UserProfile
    suspend fun findMatch(): MatchResult
}