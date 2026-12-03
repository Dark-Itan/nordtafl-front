package com.example.nordtafl.features.profile

import com.example.nordtafl.features.profile.domain.repository.ProfileRepository
import com.example.nordtafl.features.profile.domain.repository.UserProfileData

/**
 * Fake de ProfileRepository para los tests del ViewModel.
 * Fase 2: el contrato ya devuelve Result<T>; los fallos se programan con
 * Result.failure(ProfileException...) para verificar el mapeo a UiState.
 */
class FakeProfileRepository : ProfileRepository {

    // --- getProfile ---
    var profile = UserProfileData(
        nombre = "Ragnar",
        correo = "vikingo@nordtafl.com",
        avatarUrl = null,
        huellaActivada = false
    )
    var profileResult: Result<UserProfileData>? = null
    var getProfileCalls = 0

    // --- updateProfile ---
    var updateProfileResult: Result<Unit> = Result.success(Unit)
    val updateProfileCalls = mutableListOf<String>()

    // --- uploadAvatar ---
    var uploadAvatarResult: Result<String> = Result.success("https://cdn.nordtafl.com/avatar.png")
    val uploadAvatarCalls = mutableListOf<Pair<ByteArray, String>>()

    // --- toggleBiometrics ---
    var toggleBiometricsResult: Result<Unit> = Result.success(Unit)
    val toggleBiometricsCalls = mutableListOf<Boolean>()
    var biometricPreference = false

    // --- changePassword ---
    var changePasswordResult: Result<Unit> = Result.success(Unit)
    val changePasswordCalls = mutableListOf<Pair<String, String>>()

    // --- requestDeleteOtp ---
    var requestDeleteOtpResult: Result<Unit> = Result.success(Unit)
    val requestDeleteOtpCalls = mutableListOf<String>()

    // --- verifyDeleteOtp ---
    var verifyDeleteOtpResult: Result<String> = Result.success("confirmation-token")
    val verifyDeleteOtpCalls = mutableListOf<Pair<String, String>>()

    // --- deleteAccount ---
    var deleteAccountResult: Result<Unit> = Result.success(Unit)
    val deleteAccountCalls = mutableListOf<String>()

    override suspend fun getProfile(): Result<UserProfileData> {
        getProfileCalls++
        return profileResult ?: Result.success(profile)
    }

    override suspend fun updateProfile(nuevoNombre: String): Result<Unit> {
        updateProfileCalls += nuevoNombre
        return updateProfileResult
    }

    override suspend fun uploadAvatar(fileBytes: ByteArray, fileName: String): Result<String> {
        uploadAvatarCalls += fileBytes to fileName
        return uploadAvatarResult
    }

    override suspend fun toggleBiometrics(enabled: Boolean): Result<Unit> {
        toggleBiometricsCalls += enabled
        return toggleBiometricsResult
    }

    override fun isBiometricEnabled(): Boolean = biometricPreference

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        changePasswordCalls += currentPassword to newPassword
        return changePasswordResult
    }

    override suspend fun requestDeleteOtp(correo: String): Result<Unit> {
        requestDeleteOtpCalls += correo
        return requestDeleteOtpResult
    }

    override suspend fun verifyDeleteOtp(correo: String, otp: String): Result<String> {
        verifyDeleteOtpCalls += correo to otp
        return verifyDeleteOtpResult
    }

    override suspend fun deleteAccount(confirmationToken: String): Result<Unit> {
        deleteAccountCalls += confirmationToken
        return deleteAccountResult
    }
}
