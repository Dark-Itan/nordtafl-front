package com.example.nordtafl.features.profile.domain.repository

data class UserProfileData(
    val nombre: String,
    val correo: String,
    val avatarUrl: String?,
    val huellaActivada: Boolean
)

interface ProfileRepository {
    suspend fun getProfile(): UserProfileData
    suspend fun updateProfile(nuevoNombre: String): Boolean
    suspend fun uploadAvatar(fileBytes: ByteArray, fileName: String): String?
    suspend fun toggleBiometrics(enabled: Boolean): Boolean
    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean

    suspend fun requestDeleteOtp(correo: String): Boolean
    suspend fun verifyDeleteOtp(correo: String, otp: String): String?
    suspend fun deleteAccount(confirmationToken: String): Boolean
}