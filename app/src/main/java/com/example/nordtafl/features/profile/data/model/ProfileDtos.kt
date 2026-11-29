package com.example.nordtafl.features.profile.data.model

data class UserProfileResponse(val success: Boolean, val data: UserProfileData)

data class UserProfileData(
    val id: String,
    val nombre: String,
    val correo: String,
    val rol: String,
    val estado: String,
    val avatarUrl: String? = null
)

data class UpdateProfileRequest(val nombre: String)

data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)

data class UploadAvatarResponse(val success: Boolean, val data: UploadAvatarData)

data class UploadAvatarData(val avatarUrl: String, val mensaje: String)

data class UserStatsResponse(val success: Boolean, val data: UserStatsData)
data class UserStatsData(val elo: Int, val partidasJugadas: Int)
data class DeleteAccountRequest(val codigoOtp: String)


