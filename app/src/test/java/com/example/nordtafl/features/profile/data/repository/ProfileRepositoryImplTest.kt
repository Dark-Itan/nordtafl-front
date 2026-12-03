package com.example.nordtafl.features.profile.data.repository

import com.example.nordtafl.core.security.FakeSessionPreferences
import com.example.nordtafl.core.testing.httpError
import com.example.nordtafl.features.auth.data.model.VerifyOtpData
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.profile.data.FakeProfileApiService
import com.example.nordtafl.features.profile.data.datasource.ProfileRemoteDataSource
import com.example.nordtafl.features.profile.data.model.UploadAvatarData
import com.example.nordtafl.features.profile.data.model.UploadAvatarResponse
import com.example.nordtafl.features.profile.data.model.UserProfileData
import com.example.nordtafl.features.profile.data.model.UserProfileResponse
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FASE 2 — Contrato del repositorio:
 *  - Result<T> con fallos tipados.
 *  - TokenManager encapsulado (vía SessionPreferences).
 *  - Mapeo de DTO nulo -> dominio con defaults.
 *  - 401 -> SessionExpired.
 */
class ProfileRepositoryImplTest {

    private val api = FakeProfileApiService()
    private val preferences = FakeSessionPreferences()
    private val repository = ProfileRepositoryImpl(ProfileRemoteDataSource(api), preferences)

    // ---------------------------------------------------------------- getProfile

    @Test
    fun `getProfile mapea campos nulos a valores por defecto`() = runBlocking {
        api.profileResponse = UserProfileResponse(
            success = true,
            data = UserProfileData(nombre = null, correo = null, avatarUrl = null)
        )
        preferences.biometricEnabled = true

        val profile = repository.getProfile().getOrThrow()

        assertEquals("", profile.nombre)
        assertEquals("", profile.correo)
        assertNull(profile.avatarUrl)
        assertTrue(profile.huellaActivada)
    }

    @Test
    fun `getProfile sin data devuelve Unexpected`() = runBlocking {
        api.profileResponse = UserProfileResponse(success = true, data = null)

        val error = repository.getProfile().exceptionOrNull()

        assertTrue(error is ProfileException.Unexpected)
    }

    @Test
    fun `getProfile sin token devuelve SessionExpired sin llamar al backend`() = runBlocking {
        preferences.accessToken = null

        val error = repository.getProfile().exceptionOrNull()

        assertTrue(error is ProfileException.SessionExpired)
        assertEquals(0, api.profileCalls)
    }

    @Test
    fun `getProfile con 401 devuelve SessionExpired`() = runBlocking {
        api.failure = httpError(401, "Token expirado", "UNAUTHORIZED")

        val error = repository.getProfile().exceptionOrNull()

        assertTrue(error is ProfileException.SessionExpired)
    }

    // ---------------------------------------------------------------- updateProfile

    @Test
    fun `updateProfile exitoso devuelve success`() = runBlocking {
        val result = repository.updateProfile("Aragorn")

        assertTrue(result.isSuccess)
        assertEquals(1, api.updateProfileCalls)
    }

    @Test
    fun `updateProfile propaga el detalle y el codigo del backend`() = runBlocking {
        api.failure = httpError(400, "El nombre ya está en uso", "NAME_TAKEN")

        val error = repository.updateProfile("Aragorn").exceptionOrNull()

        assertTrue(error is ProfileException.Server)
        assertEquals("El nombre ya está en uso", error?.message)
        assertEquals("NAME_TAKEN", (error as ProfileException.Server).apiException.code)
    }

    // ---------------------------------------------------------------- uploadAvatar

    @Test
    fun `uploadAvatar sin url devuelve Unexpected`() = runBlocking {
        api.avatarResponse = UploadAvatarResponse(
            success = true,
            data = UploadAvatarData(avatarUrl = null, mensaje = null)
        )

        val error = repository.uploadAvatar(byteArrayOf(1, 2), "avatar.jpg").exceptionOrNull()

        assertTrue(error is ProfileException.Unexpected)
    }

    @Test
    fun `uploadAvatar exitoso devuelve la url`() = runBlocking {
        val url = repository.uploadAvatar(byteArrayOf(1, 2), "avatar.jpg").getOrThrow()

        assertEquals("https://cdn.nordtafl.com/avatar.png", url)
    }

    // ---------------------------------------------------------------- biometría

    @Test
    fun `toggleBiometrics persiste la preferencia local`() = runBlocking {
        val result = repository.toggleBiometrics(true)

        assertTrue(result.isSuccess)
        assertEquals(listOf(true), preferences.savedBiometricValues)
        assertTrue(repository.isBiometricEnabled())
    }

    @Test
    fun `toggleBiometrics con almacenamiento no disponible devuelve Unexpected`() = runBlocking {
        preferences.saveBiometricResult = false

        val error = repository.toggleBiometrics(true).exceptionOrNull()

        assertTrue(error is ProfileException.Unexpected)
        assertTrue(!preferences.biometricEnabled)
    }

    // ---------------------------------------------------------------- OTP / borrado

    @Test
    fun `verifyDeleteOtp sin token de confirmacion devuelve Validation`() = runBlocking {
        api.verifyOtpResponse = VerifyOtpResponse(
            success = true,
            data = VerifyOtpData(
                verificado = true,
                proposito = "ELIMINAR_CUENTA",
                mensaje = "ok",
                accessToken = null
            )
        )

        val error = repository.verifyDeleteOtp("vikingo@nordtafl.com", "123456").exceptionOrNull()

        assertEquals("Código OTP inválido", error?.message)
        assertTrue(error is ProfileException.Validation)
    }

    @Test
    fun `deleteAccount exitoso devuelve success`() = runBlocking {
        val result = repository.deleteAccount("confirmation-token")

        assertTrue(result.isSuccess)
        assertEquals(1, api.deleteAccountCalls)
    }

    @Test
    fun `changePassword exitoso devuelve success`() = runBlocking {
        val result = repository.changePassword("actual", "nueva")

        assertTrue(result.isSuccess)
        assertEquals(1, api.changePasswordCalls)
    }
}
