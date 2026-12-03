package com.example.nordtafl.features.profile

import com.example.nordtafl.features.auth.domain.model.UserSession
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import com.example.nordtafl.features.auth.domain.repository.GoogleAuthResult

/**
 * Fake de AuthRepository limitado a lo que usa ProfileViewModel: logout().
 * El resto de operaciones falla explícitamente para detectar dependencias ocultas
 * si el ViewModel empieza a usarlas sin que lo sepamos.
 */
class FakeAuthRepository : AuthRepository {

    var logoutResult: Result<Unit> = Result.success(Unit)
    var logoutCalls = 0

    override suspend fun logout(): Result<Unit> {
        logoutCalls++
        return logoutResult
    }

    override fun getCurrentSession(): UserSession? = null

    override suspend fun login(correo: String, password: String): Result<UserSession> =
        notUsed("login")

    override suspend fun register(nombre: String, correo: String, password: String): Result<Unit> =
        notUsed("register")

    override suspend fun verifyOtp(correo: String, codigo: String): Result<Unit> =
        notUsed("verifyOtp")

    override suspend fun requestOtp(correo: String, proposito: String): Result<Unit> =
        notUsed("requestOtp")

    override suspend fun loginWithGoogle(idToken: String): Result<GoogleAuthResult> =
        notUsed("loginWithGoogle")

    override suspend fun refreshToken(refreshToken: String): Result<UserSession> =
        notUsed("refreshToken")

    private fun notUsed(operation: String): Nothing =
        error("FakeAuthRepository.$operation no debería usarse en ProfileViewModelTest")
}
