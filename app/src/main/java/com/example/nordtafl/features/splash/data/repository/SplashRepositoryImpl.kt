package com.example.nordtafl.features.splash.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.splash.data.datasource.SplashRemoteDataSource
import com.example.nordtafl.features.splash.domain.repository.SplashRepository

class SplashRepositoryImpl(
    private val remoteDataSource: SplashRemoteDataSource,
    private val tokenManager: TokenManager
) : SplashRepository {

    override suspend fun validateSession(): Boolean {
        // 1. Buscamos el token en la bóveda del teléfono
        val token = tokenManager.getAccessToken()

        // 2. Si no hay token, ni siquiera hacemos la petición
        if (token.isNullOrBlank()) {
            return false
        }

        // 3. Si hay token, preguntamos al backend si es válido
        return remoteDataSource.validateSession(token)
    }
}