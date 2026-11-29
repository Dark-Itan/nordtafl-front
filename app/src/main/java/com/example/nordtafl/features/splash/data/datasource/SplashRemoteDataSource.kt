package com.example.nordtafl.features.splash.data.datasource

import com.example.nordtafl.features.profile.data.remote.ProfileApiService
import retrofit2.HttpException

class SplashRemoteDataSource(
    private val profileApiService: ProfileApiService
) {

    suspend fun validateSession(token: String): Boolean {
        return try {
            profileApiService.getUserProfile("Bearer $token")
            true // Si responde 200 OK, el token es válido
        } catch (e: HttpException) {
            false // 401 o 403: token expirado o en blacklist
        } catch (e: Exception) {
            false // Error de red (sin internet)
        }
    }
}