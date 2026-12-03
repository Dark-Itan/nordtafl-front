package com.example.nordtafl.features.profile.data.model

/*
 * DTOs de red (Gson).
 *
 * Todos los campos que pueden faltar en la respuesta son nullables con default:
 * Gson instancia los objetos sin llamar al constructor, así que un campo ausente
 * llega como null aunque el tipo sea no-null (AGENTS.md §5 "Mapeo de Nulidad").
 * El repositorio es quien traduce null -> valor por defecto de dominio.
 */

data class UserProfileResponse(
    val success: Boolean = false,
    val data: UserProfileData? = null
)

data class UserProfileData(
    val id: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val rol: String? = null,
    val estado: String? = null,
    val avatarUrl: String? = null
)

data class UpdateProfileRequest(val nombre: String)

data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)

data class UploadAvatarResponse(
    val success: Boolean = false,
    val data: UploadAvatarData? = null
)

data class UploadAvatarData(
    val avatarUrl: String? = null,
    val mensaje: String? = null
)

data class UserStatsResponse(val success: Boolean, val data: UserStatsData)
data class UserStatsData(val elo: Int, val partidasJugadas: Int)
data class DeleteAccountRequest(val codigoOtp: String)
