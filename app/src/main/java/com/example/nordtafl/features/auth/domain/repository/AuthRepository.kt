package com.example.nordtafl.features.auth.domain.repository

import com.example.nordtafl.features.auth.domain.model.UserSession

sealed class GoogleAuthResult {
    data class Success(val session: UserSession) : GoogleAuthResult()
    data class RequiresVerification(val correo: String) : GoogleAuthResult()
}

interface AuthRepository {
    suspend fun login(correo: String, password: String): Result<UserSession>
    suspend fun register(nombre: String, correo: String, password: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    fun getCurrentSession(): UserSession?
    suspend fun verifyOtp(correo: String, codigo: String): Result<Unit>
    suspend fun requestOtp(correo: String, proposito: String): Result<Unit>
    suspend fun loginWithGoogle(idToken: String): Result<GoogleAuthResult>
    suspend fun refreshToken(refreshToken: String): Result<UserSession>
}