package com.example.nordtafl.core.network

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.model.RefreshTokenRequest
import com.example.nordtafl.features.auth.data.remote.AuthApiService
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val authApiService: AuthApiService
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        // 1. Detener bucle: Si la petición ya se reintentó una vez y volvió a fallar (401),
        // significa que el refresco falló o el nuevo token también es inválido.
        if (responseCount(response) >= 2) {
            runBlocking { tokenManager.clearTokens() }
            return null
        }

        return runBlocking {
            mutex.withLock {
                val storedAccessToken = tokenManager.getAccessToken()
                val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")

                // 2. Sincronización: Si otra petición paralela ya refrescó el token, 
                // el token en el storage será diferente al que falló en esta petición.
                if (!storedAccessToken.isNullOrBlank() && storedAccessToken != requestToken) {
                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $storedAccessToken")
                        .build()
                }

                // 3. Obtener refresh token para renovar sesión.
                val refreshToken = tokenManager.getRefreshToken()
                if (refreshToken.isNullOrBlank()) {
                    tokenManager.clearTokens()
                    return@runBlocking null
                }

                try {
                    // 4. Llamada al endpoint de refresco (usa authApiService sin interceptores)
                    val refreshResponse = authApiService.refreshToken(RefreshTokenRequest(refreshToken))

                    if (refreshResponse.success && refreshResponse.data?.accessToken != null) {
                        val data = refreshResponse.data
                        
                        // 5. Guardado síncrono (commit) para asegurar consistencia
                        tokenManager.saveTokens(data.accessToken, data.refreshToken)

                        // 6. Reintentar con el nuevo token
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${data.accessToken}")
                            .build()
                    } else {
                        // El refresh token ha sido rechazado por el servidor
                        tokenManager.clearTokens()
                        null
                    }
                } catch (e: Exception) {
                    // Error de red o parseo durante el refresco
                    tokenManager.clearTokens()
                    null
                }
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var priorResponse = response.priorResponse
        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }
        return count
    }
}
