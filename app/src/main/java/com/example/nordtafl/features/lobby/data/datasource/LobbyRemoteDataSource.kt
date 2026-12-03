package com.example.nordtafl.features.lobby.data.datasource

import com.example.nordtafl.features.auth.data.model.LogoutRequest
import com.example.nordtafl.features.auth.data.remote.AuthApiService
import com.example.nordtafl.features.game.data.model.MatchmakingResponse
import com.example.nordtafl.features.game.data.remote.GameApiService
import com.example.nordtafl.features.profile.data.model.UserProfileResponse
import com.example.nordtafl.features.profile.data.model.UserStatsResponse
import com.example.nordtafl.features.profile.data.remote.ProfileApiService

class LobbyRemoteDataSource(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val gameApiService: GameApiService
) {

    suspend fun getUserProfile(token: String): UserProfileResponse {
        return profileApiService.getUserProfile("Bearer $token")
    }

    suspend fun getUserStats(token: String): UserStatsResponse {
        return profileApiService.getUserStats("Bearer $token")
    }

    suspend fun findMatchmaking(token: String): MatchmakingResponse {
        return gameApiService.findMatchmaking("Bearer $token")
    }

    suspend fun logout(token: String, refreshToken: String): Boolean {
        return try {
            authApiService.logout("Bearer $token", LogoutRequest(refreshToken))
            true
        } catch (e: Exception) {
            false
        }
    }
}