package com.example.nordtafl.features.auth.data.model

data class LoginRequest(val correo: String, val password: String)
data class LoginResponse(val success: Boolean, val data: LoginData)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserData
)

data class UserData(val id: String, val nombre: String, val correo: String, val rol: String)

data class LogoutRequest(
    val refreshToken: String
)

data class RegisterRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String = "jugador",
    val aceptoTerminos: Boolean = true
)
data class RegisterResponse(val success: Boolean, val data: UserData)

data class VerifyOtpRequest(val correo: String, val codigo: String, val proposito: String = "verificacion_cuenta")
data class VerifyOtpResponse(val success: Boolean, val data: VerifyOtpData)

data class VerifyOtpData(
    val verificado: Boolean,
    val proposito: String,
    val mensaje: String,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: UserData? = null
)

data class GoogleLoginRequest(val idToken: String)

data class GoogleResponseData(
    val success: Boolean,
    val data: GoogleResponseContent
)

data class GoogleResponseContent(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresIn: Long? = null,
    val tokenType: String? = null,
    val user: UserData? = null,
    val isNewUser: Boolean? = null,
    val requiereVerificacion: Boolean? = null,
    val correo: String? = null,
    val mensaje: String? = null
)

data class RequestOtpRequest(val correo: String, val proposito: String = "verificacion_cuenta")
data class RequestOtpResponse(val success: Boolean, val data: RequestOtpData)
data class RequestOtpData(val mensaje: String, val expiraEn: Long)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenResponseWrapper(
    val success: Boolean,
    val data: RefreshTokenData,
    val meta: MetaData? = null
)

data class RefreshTokenData(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val tokenType: String
)

data class MetaData(
    val timestamp: String? = null,
    val version: String? = null
)