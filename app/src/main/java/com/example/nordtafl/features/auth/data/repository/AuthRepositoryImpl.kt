package com.example.nordtafl.features.auth.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.datasource.AuthRemoteDataSource
import com.example.nordtafl.features.auth.domain.model.UserSession
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import com.example.nordtafl.features.auth.domain.repository.GoogleAuthResult

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(correo: String, password: String): Result<UserSession> {
        return try {
            val response = remoteDataSource.login(correo, password)
            if (response.success) {
                val data = response.data
                tokenManager.saveTokens(data.accessToken, data.refreshToken)
                Result.success(
                    UserSession(
                        userId = data.user.id, nombre = data.user.nombre, correo = data.user.correo,
                        rol = data.user.rol, accessToken = data.accessToken, refreshToken = data.refreshToken
                    )
                )
            } else {
                Result.failure(Exception("Credenciales incorrectas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(nombre: String, correo: String, password: String): Result<Unit> {
        return try {
            val response = remoteDataSource.register(nombre, correo, password, "jugador", true)
            if (response.success) Result.success(Unit) else Result.failure(Exception("No se pudo completar el registro"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            val token = tokenManager.getAccessToken()
            val refreshToken = tokenManager.getRefreshToken()

            if (token != null && refreshToken != null) {
                try {
                    remoteDataSource.logout(token, refreshToken)
                } catch (e: Exception) {
                    // Si falla el backend, igual limpiamos localmente
                }
            }

            tokenManager.clearTokens()
            Result.success(Unit)
        } catch (e: Exception) {
            tokenManager.clearTokens()
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(correo: String, codigo: String): Result<Unit> {
        return try {
            val response = remoteDataSource.verifyOtp(correo, codigo)
            if (response.success && response.data.verificado) {
                response.data.accessToken?.let { token ->
                    tokenManager.saveTokens(token, response.data.refreshToken ?: "")
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Código OTP incorrecto o expirado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<GoogleAuthResult> {
        return try {
            val response = remoteDataSource.loginWithGoogle(idToken)
            if (response.success) {
                val data = response.data

                if (data.requiereVerificacion == true) {
                    Result.success(GoogleAuthResult.RequiresVerification(data.correo ?: ""))
                } else if (data.accessToken != null && data.user != null) {
                    tokenManager.saveTokens(data.accessToken, data.refreshToken ?: "")
                    Result.success(
                        GoogleAuthResult.Success(
                            UserSession(
                                userId = data.user.id, nombre = data.user.nombre, correo = data.user.correo,
                                rol = data.user.rol, accessToken = data.accessToken, refreshToken = data.refreshToken ?: ""
                            )
                        )
                    )
                } else {
                    Result.failure(Exception("Respuesta inesperada del servidor"))
                }
            } else {
                Result.failure(Exception("Fallo el login con Google"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun requestOtp(correo: String, proposito: String): Result<Unit> {
        return try {
            val response = remoteDataSource.requestOtp(correo)
            if (response.success) Result.success(Unit)
            else Result.failure(Exception("No se pudo reenviar el código"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentSession(): UserSession? {
        return null
    }

    override suspend fun refreshToken(refreshToken: String): Result<UserSession> {
        return try {
            val response = remoteDataSource.refreshToken(refreshToken)
            if (response.success) {
                val data = response.data
                tokenManager.saveTokens(data.accessToken, data.refreshToken)
                Result.success(
                    UserSession(
                        userId = "", nombre = "", correo = "", rol = "",
                        accessToken = data.accessToken, refreshToken = data.refreshToken
                    )
                )
            } else {
                Result.failure(Exception("Refresh token inválido"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}