package com.example.nordtafl.features.auth.data.datasource

import com.example.nordtafl.core.network.ApiErrorResponse
import com.example.nordtafl.core.network.ApiException
import com.example.nordtafl.features.auth.data.model.GoogleLoginRequest
import com.example.nordtafl.features.auth.data.model.GoogleResponseData
import com.example.nordtafl.features.auth.data.model.LoginRequest
import com.example.nordtafl.features.auth.data.model.LoginResponse
import com.example.nordtafl.features.auth.data.model.LogoutRequest
import com.example.nordtafl.features.auth.data.model.RegisterRequest
import com.example.nordtafl.features.auth.data.model.RegisterResponse
import com.example.nordtafl.features.auth.data.model.RequestOtpRequest
import com.example.nordtafl.features.auth.data.model.RequestOtpResponse
import com.example.nordtafl.features.auth.data.model.VerifyOtpRequest
import com.example.nordtafl.features.auth.data.model.VerifyOtpResponse
import com.example.nordtafl.features.auth.data.remote.AuthApiService
import com.example.nordtafl.features.auth.data.model.RefreshTokenRequest
import com.example.nordtafl.features.auth.data.model.RefreshTokenResponseWrapper
import com.google.gson.Gson
import retrofit2.HttpException

class AuthRemoteDataSource(
    private val authApiService: AuthApiService
) {

    private val gson = Gson()

    suspend fun login(correo: String, password: String): LoginResponse {
        return try {
            authApiService.login(LoginRequest(correo, password))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun register(
        nombre: String,
        correo: String,
        password: String,
        rol: String = "jugador",
        aceptoTerminos: Boolean = true
    ): RegisterResponse {
        return try {
            authApiService.register(RegisterRequest(nombre, correo, password, rol, aceptoTerminos))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun verifyOtp(correo: String, codigo: String): VerifyOtpResponse {
        return try {
            authApiService.verifyOtp(VerifyOtpRequest(correo, codigo))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun loginWithGoogle(idToken: String): GoogleResponseData {
        return try {
            authApiService.loginWithGoogle(GoogleLoginRequest(idToken))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun requestOtp(correo: String): RequestOtpResponse {
        return try {
            authApiService.requestOtp(RequestOtpRequest(correo))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun logout(token: String, refreshToken: String) {
        authApiService.logout("Bearer $token", LogoutRequest(refreshToken))
    }

    suspend fun refreshToken(refreshToken: String): RefreshTokenResponseWrapper {
        return authApiService.refreshToken(RefreshTokenRequest(refreshToken))
    }

    private fun parseError(e: HttpException): ApiException {
        val errorBody = e.response()?.errorBody()?.string()
        return try {
            val apiError = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            ApiException(apiError.detail, apiError.code)
        } catch (ex: Exception) {
            ApiException("Error inesperado en el servidor")
        }
    }
}