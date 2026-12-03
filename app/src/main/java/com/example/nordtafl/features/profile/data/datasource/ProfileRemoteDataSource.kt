package com.example.nordtafl.features.profile.data.datasource

import com.example.nordtafl.core.network.ApiErrorResponse
import com.example.nordtafl.core.network.ApiException
import com.example.nordtafl.features.auth.data.model.RequestOtpRequest
import com.example.nordtafl.features.auth.data.model.RequestOtpResponse
import com.example.nordtafl.features.auth.data.model.VerifyOtpRequest
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.profile.data.model.ChangePasswordRequest
import com.example.nordtafl.features.profile.data.model.UpdateProfileRequest
import com.example.nordtafl.features.profile.data.model.UploadAvatarResponse
import com.example.nordtafl.features.profile.data.model.UserProfileResponse
import com.example.nordtafl.features.profile.data.remote.ProfileApiService
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

/**
 * DataSource remoto de Profile.
 *
 * Contrato de errores (AGENTS.md §3):
 *  - HttpException  -> ApiException con el `detail` real del backend.
 *  - Cualquier otra -> se propaga intacta (IOException, etc.).
 *
 * Aquí NO se decide si una operación "tuvo éxito": eso es responsabilidad del
 * repositorio/UseCase. Un fallo nunca se convierte en `false` o `null`.
 */
class ProfileRemoteDataSource(
    private val profileApiService: ProfileApiService
) {

    private val gson = Gson()

    suspend fun getProfile(token: String): UserProfileResponse =
        call { profileApiService.getUserProfile("Bearer $token") }

    suspend fun updateProfile(token: String, nuevoNombre: String): UserProfileResponse =
        call { profileApiService.updateProfile("Bearer $token", UpdateProfileRequest(nuevoNombre)) }

    suspend fun uploadAvatar(token: String, fileBytes: ByteArray, fileName: String): UploadAvatarResponse {
        val requestFile = fileBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", fileName, requestFile)
        return call { profileApiService.uploadAvatar("Bearer $token", body) }
    }

    suspend fun changePassword(token: String, currentPassword: String, newPassword: String) {
        call {
            profileApiService.changePassword(
                "Bearer $token",
                ChangePasswordRequest(currentPassword, newPassword)
            )
        }
    }

    suspend fun requestDeleteOtp(correo: String): RequestOtpResponse =
        call {
            profileApiService.requestDeleteOtp(
                RequestOtpRequest(correo = correo, proposito = "ELIMINAR_CUENTA")
            )
        }

    suspend fun verifyDeleteOtp(correo: String, otp: String): VerifyOtpResponse =
        call {
            profileApiService.verifyDeleteOtp(
                VerifyOtpRequest(correo = correo, codigo = otp, proposito = "ELIMINAR_CUENTA")
            )
        }

    suspend fun deleteAccount(token: String, confirmationToken: String) {
        call { profileApiService.deleteAccount("Bearer $token", confirmationToken) }
    }

    /**
     * Punto único de ejecución: traduce HttpException y deja pasar el resto.
     * 401 se traduce a sesión expirada (el backend usa 401 para tokens inválidos).
     */
    private suspend fun <T> call(block: suspend () -> T): T =
        try {
            block()
        } catch (e: HttpException) {
            if (e.code() == 401) throw ProfileException.SessionExpired()
            throw e.toApiException()
        }

    private fun HttpException.toApiException(): ApiException {
        val errorBody = response()?.errorBody()?.string()
        return try {
            val apiError = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            ApiException(apiError.detail, apiError.code)
        } catch (ex: Exception) {
            ApiException("Error inesperado en el servidor")
        }
    }
}
