package com.example.nordtafl.features.profile.data.repository

import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.profile.data.datasource.ProfileRemoteDataSource
import com.example.nordtafl.features.profile.domain.repository.ProfileRepository
import com.example.nordtafl.features.profile.domain.repository.UserProfileData

class ProfileRepositoryImpl(
    private val remoteDataSource: ProfileRemoteDataSource,
    private val tokenManager: TokenManager
) : ProfileRepository {

    override suspend fun getProfile(): UserProfileData {
        val token = tokenManager.getAccessToken() ?: throw Exception("Sesión expirada")
        val response = remoteDataSource.getProfile(token)
        val data = response.data
        return UserProfileData(
            nombre = data.nombre,
            correo = data.correo,
            avatarUrl = data.avatarUrl,
            huellaActivada = false
        )
    }

    override suspend fun updateProfile(nuevoNombre: String): Boolean {
        val token = tokenManager.getAccessToken() ?: return false
        return try {
            remoteDataSource.updateProfile(token, nuevoNombre)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun uploadAvatar(fileBytes: ByteArray, fileName: String): String? {
        val token = tokenManager.getAccessToken() ?: return null
        return try {
            val response = remoteDataSource.uploadAvatar(token, fileBytes, fileName)
            if (response.success) response.data.avatarUrl else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun toggleBiometrics(enabled: Boolean): Boolean {
        return true
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val token = tokenManager.getAccessToken() ?: return false
        return remoteDataSource.changePassword(token, currentPassword, newPassword)
    }

    override suspend fun requestDeleteOtp(correo: String): Boolean {
        return remoteDataSource.requestDeleteOtp(correo)
    }

    override suspend fun verifyDeleteOtp(correo: String, otp: String): String? {
        return remoteDataSource.verifyDeleteOtp(correo, otp)
    }

    override suspend fun deleteAccount(confirmationToken: String): Boolean {
        val token = tokenManager.getAccessToken() ?: return false
        return remoteDataSource.deleteAccount(token, confirmationToken)
    }
}