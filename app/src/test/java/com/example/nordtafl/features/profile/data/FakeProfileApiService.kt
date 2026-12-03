package com.example.nordtafl.features.profile.data

import com.example.nordtafl.features.auth.data.model.RequestOtpRequest
import com.example.nordtafl.features.auth.data.model.RequestOtpData
import com.example.nordtafl.features.auth.data.model.RequestOtpResponse
import com.example.nordtafl.features.auth.data.model.VerifyOtpData
import com.example.nordtafl.features.auth.data.model.VerifyOtpRequest
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.profile.data.model.ChangePasswordRequest
import com.example.nordtafl.features.profile.data.model.UpdateProfileRequest
import com.example.nordtafl.features.profile.data.model.UploadAvatarData
import com.example.nordtafl.features.profile.data.model.UploadAvatarResponse
import com.example.nordtafl.features.profile.data.model.UserProfileData
import com.example.nordtafl.features.profile.data.model.UserProfileResponse
import com.example.nordtafl.features.profile.data.model.UserStatsResponse
import com.example.nordtafl.features.profile.data.remote.ProfileApiService
import okhttp3.MultipartBody

/**
 * Fake compartido de ProfileApiService para los tests de la capa Data.
 * Permite simular respuestas exitosas y fallos de red/HTTP sin MockWebServer.
 */
class FakeProfileApiService : ProfileApiService {

    var failure: Throwable? = null

    var profileCalls = 0
    var profileResponse: UserProfileResponse = UserProfileResponse(
        success = true,
        data = UserProfileData(
            id = "1",
            nombre = "Ragnar",
            correo = "vikingo@nordtafl.com",
            rol = "jugador",
            estado = "activo",
            avatarUrl = null
        )
    )

    var updateProfileCalls = 0
    var updateProfileResponse: UserProfileResponse = profileResponse

    var avatarCalls = 0
    var avatarResponse: UploadAvatarResponse = UploadAvatarResponse(
        success = true,
        data = UploadAvatarData(
            avatarUrl = "https://cdn.nordtafl.com/avatar.png",
            mensaje = "ok"
        )
    )

    var changePasswordCalls = 0

    var requestOtpCalls = 0
    var requestOtpResponse: RequestOtpResponse = RequestOtpResponse(
        success = true,
        data = RequestOtpData(mensaje = "enviado", expiraEn = 300)
    )

    var verifyOtpCalls = 0
    var verifyOtpResponse: VerifyOtpResponse = VerifyOtpResponse(
        success = true,
        data = VerifyOtpData(
            verificado = true,
            proposito = "ELIMINAR_CUENTA",
            mensaje = "ok",
            accessToken = "confirmation-token"
        )
    )

    var deleteAccountCalls = 0

    override suspend fun getUserProfile(bearerToken: String): UserProfileResponse {
        profileCalls++
        failIfNeeded()
        return profileResponse
    }

    override suspend fun updateProfile(
        bearerToken: String,
        request: UpdateProfileRequest
    ): UserProfileResponse {
        updateProfileCalls++
        failIfNeeded()
        return updateProfileResponse
    }

    override suspend fun changePassword(bearerToken: String, request: ChangePasswordRequest) {
        changePasswordCalls++
        failIfNeeded()
    }

    override suspend fun uploadAvatar(
        bearerToken: String,
        file: MultipartBody.Part
    ): UploadAvatarResponse {
        avatarCalls++
        failIfNeeded()
        return avatarResponse
    }

    override suspend fun getUserStats(bearerToken: String): UserStatsResponse =
        error("getUserStats no usado en los tests de Profile")

    override suspend fun requestDeleteOtp(request: RequestOtpRequest): RequestOtpResponse {
        requestOtpCalls++
        failIfNeeded()
        return requestOtpResponse
    }

    override suspend fun verifyDeleteOtp(request: VerifyOtpRequest): VerifyOtpResponse {
        verifyOtpCalls++
        failIfNeeded()
        return verifyOtpResponse
    }

    override suspend fun deleteAccount(bearerToken: String, confirmationToken: String) {
        deleteAccountCalls++
        failIfNeeded()
    }

    private fun failIfNeeded() {
        failure?.let { throw it }
    }
}
