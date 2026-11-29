package com.example.nordtafl.features.profile.data.remote

import com.example.nordtafl.features.auth.data.model.RequestOtpRequest
import com.example.nordtafl.features.auth.data.model.RequestOtpResponse
import com.example.nordtafl.features.auth.data.model.VerifyOtpRequest
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.profile.data.model.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ProfileApiService {

    @GET("api/v1/users/me")
    suspend fun getUserProfile(@Header("Authorization") bearerToken: String): UserProfileResponse

    @PUT("api/v1/users/me")
    suspend fun updateProfile(
        @Header("Authorization") bearerToken: String,
        @Body request: UpdateProfileRequest
    ): UserProfileResponse

    @PUT("api/v1/auth/password/change")
    suspend fun changePassword(
        @Header("Authorization") bearerToken: String,
        @Body request: ChangePasswordRequest
    ): Unit

    @Multipart
    @POST("api/v1/users/me/avatar")
    suspend fun uploadAvatar(
        @Header("Authorization") bearerToken: String,
        @Part file: MultipartBody.Part
    ): UploadAvatarResponse

    @GET("api/v1/users/me/stats")
    suspend fun getUserStats(@Header("Authorization") bearerToken: String): UserStatsResponse

    @POST("api/v1/auth/otp/request")
    suspend fun requestDeleteOtp(
        @Body request: RequestOtpRequest
    ): RequestOtpResponse

    @POST("api/v1/auth/otp/verify")
    suspend fun verifyDeleteOtp(
        @Body request: VerifyOtpRequest
    ): VerifyOtpResponse

    @DELETE("api/v1/users/me")
    suspend fun deleteAccount(
        @Header("Authorization") bearerToken: String,
        @Header("X-Confirmation-Token") confirmationToken: String
    ): Unit
}