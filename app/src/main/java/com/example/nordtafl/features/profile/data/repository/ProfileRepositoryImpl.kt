package com.example.nordtafl.features.profile.data.repository

import com.example.nordtafl.core.security.SessionPreferences
import com.example.nordtafl.features.profile.data.datasource.ProfileRemoteDataSource
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import com.example.nordtafl.features.profile.domain.exception.toProfileException
import com.example.nordtafl.features.profile.domain.repository.ProfileRepository
import com.example.nordtafl.features.profile.domain.repository.UserProfileData
import kotlinx.coroutines.CancellationException

/**
 * Implementación del contrato de dominio de Profile.
 *
 * Responsabilidades:
 *  - Obtener el token (la infraestructura de sesión vive aquí, no en el ViewModel).
 *  - Traducir DTO -> dominio manejando nulos con defaults (AGENTS.md §5).
 *  - Convertir cualquier fallo en Result.failure(ProfileException tipada).
 */
class ProfileRepositoryImpl(
    private val remoteDataSource: ProfileRemoteDataSource,
    private val preferences: SessionPreferences
) : ProfileRepository {

    override suspend fun getProfile(): Result<UserProfileData> = execute {
        val token = requireToken()
        val response = remoteDataSource.getProfile(token)
        val data = response.data ?: throw ProfileException.Unexpected(
            "El servidor no devolvió los datos del perfil"
        )
        UserProfileData(
            nombre = data.nombre.orEmpty(),
            correo = data.correo.orEmpty(),
            avatarUrl = data.avatarUrl,
            huellaActivada = preferences.isBiometricEnabled()
        )
    }

    override suspend fun updateProfile(nuevoNombre: String): Result<Unit> = execute {
        val token = requireToken()
        remoteDataSource.updateProfile(token, nuevoNombre)
        Unit
    }

    override suspend fun uploadAvatar(fileBytes: ByteArray, fileName: String): Result<String> = execute {
        val token = requireToken()
        val response = remoteDataSource.uploadAvatar(token, fileBytes, fileName)
        val avatarUrl = response.data?.avatarUrl
        if (!response.success || avatarUrl.isNullOrBlank()) {
            throw ProfileException.Unexpected("No se pudo subir el avatar")
        }
        avatarUrl
    }

    /**
     * Preferencia local de biometría. Cuando exista WebAuthn firmado, solo cambia
     * el cuerpo de este método: ni el UseCase ni el ViewModel se enteran.
     */
    override suspend fun toggleBiometrics(enabled: Boolean): Result<Unit> = execute {
        if (!preferences.saveBiometricStatus(enabled)) {
            throw ProfileException.Unexpected("No se pudo guardar la preferencia de biometría")
        }
    }

    override fun isBiometricEnabled(): Boolean = preferences.isBiometricEnabled()

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> =
        execute {
            val token = requireToken()
            remoteDataSource.changePassword(token, currentPassword, newPassword)
            Unit
        }

    override suspend fun requestDeleteOtp(correo: String): Result<Unit> = execute {
        val response = remoteDataSource.requestDeleteOtp(correo)
        if (!response.success) {
            throw ProfileException.Unexpected("No se pudo enviar el código de verificación")
        }
    }

    override suspend fun verifyDeleteOtp(correo: String, otp: String): Result<String> = execute {
        val response = remoteDataSource.verifyDeleteOtp(correo, otp)
        val confirmationToken = response.data?.accessToken
        if (!response.success || confirmationToken.isNullOrBlank()) {
            throw ProfileException.Validation("Código OTP inválido")
        }
        confirmationToken
    }

    override suspend fun deleteAccount(confirmationToken: String): Result<Unit> = execute {
        val token = requireToken()
        remoteDataSource.deleteAccount(token, confirmationToken)
        Unit
    }

    private suspend fun requireToken(): String =
        preferences.getAccessToken() ?: throw ProfileException.SessionExpired()

    /**
     * Clasifica cualquier error en ProfileException y lo devuelve como Result.failure.
     * CancellationException se relanza: nunca debe convertirse en un error de dominio.
     */
    private suspend fun <T> execute(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e.toProfileException())
        }
}
