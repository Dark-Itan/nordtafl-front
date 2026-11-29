package com.example.nordtafl.features.profile.data.datasource

import com.example.nordtafl.features.auth.data.model.RequestOtpRequest
import com.example.nordtafl.features.auth.data.model.RequestOtpResponse
import com.example.nordtafl.features.auth.data.model.VerifyOtpRequest
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.profile.data.model.ChangePasswordRequest
import com.example.nordtafl.features.profile.data.model.UpdateProfileRequest
import com.example.nordtafl.features.profile.data.model.UploadAvatarResponse
import com.example.nordtafl.features.profile.data.model.UserProfileResponse
import com.example.nordtafl.features.profile.data.remote.ProfileApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileRemoteDataSource(
    private val profileApiService: ProfileApiService
) {

    suspend fun getProfile(token: String): UserProfileResponse {
        return profileApiService.getUserProfile("Bearer $token")
    }

    suspend fun updateProfile(token: String, nuevoNombre: String): UserProfileResponse {
        return profileApiService.updateProfile("Bearer $token", UpdateProfileRequest(nuevoNombre))
    }

    suspend fun uploadAvatar(token: String, fileBytes: ByteArray, fileName: String): UploadAvatarResponse {
        val requestFile = fileBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", fileName, requestFile)
        return profileApiService.uploadAvatar("Bearer $token", body)
    }

    suspend fun changePassword(token: String, currentPassword: String, newPassword: String): Boolean {
        return try {
            profileApiService.changePassword("Bearer $token", ChangePasswordRequest(currentPassword, newPassword))
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun requestDeleteOtp(correo: String): Boolean {
        return try {
            val request = RequestOtpRequest(correo = correo, proposito = "ELIMINAR_CUENTA")
            val response = profileApiService.requestDeleteOtp(request)
            response.success
        } catch (e: Exception) {
            false
        }
    }

    suspend fun verifyDeleteOtp(correo: String, otp: String): String? {
        return try {
            val request = VerifyOtpRequest(correo = correo, codigo = otp, proposito = "ELIMINAR_CUENTA")
            val response = profileApiService.verifyDeleteOtp(request)
            if (response.success) {
                // El back devuelve el confirmationToken en el campo accessToken
                response.data.accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteAccount(token: String, confirmationToken: String): Boolean {
        return try {
            profileApiService.deleteAccount("Bearer $token", confirmationToken)
            true
        } catch (e: Exception) {
            false
        }
    }
}