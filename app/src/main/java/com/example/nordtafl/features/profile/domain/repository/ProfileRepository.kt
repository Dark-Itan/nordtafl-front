package com.example.nordtafl.features.profile.domain.repository

data class UserProfileData(
    val nombre: String,
    val correo: String,
    val avatarUrl: String?,
    val huellaActivada: Boolean
)

/**
 * Contrato de dominio de Profile.
 *
 * Todas las operaciones que pueden fallar devuelven Result<T> con un fallo
 * tipado (ProfileException). Ningún método convierte un error en false/null.
 */
interface ProfileRepository {

    suspend fun getProfile(): Result<UserProfileData>

    suspend fun updateProfile(nuevoNombre: String): Result<Unit>

    suspend fun uploadAvatar(fileBytes: ByteArray, fileName: String): Result<String>

    /**
     * Preferencia local de biometría (hoy SharedPreferences, mañana WebAuthn).
     * La implementación es responsabilidad exclusiva de la capa Data.
     */
    suspend fun toggleBiometrics(enabled: Boolean): Result<Unit>

    fun isBiometricEnabled(): Boolean

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>

    suspend fun requestDeleteOtp(correo: String): Result<Unit>

    /** @return confirmationToken necesario para deleteAccount. */
    suspend fun verifyDeleteOtp(correo: String, otp: String): Result<String>

    suspend fun deleteAccount(confirmationToken: String): Result<Unit>
}
