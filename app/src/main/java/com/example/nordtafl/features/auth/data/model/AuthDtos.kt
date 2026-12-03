package com.example.nordtafl.features.auth.data.model

data class LoginRequest(val correo: String, val password: String)
data class LoginResponse(val success: Boolean = false, val data: LoginData? = null)

data class LoginData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: UserData? = null
)

data class UserData(
    val id: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val rol: String? = null
)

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
data class RegisterResponse(val success: Boolean = false, val data: UserData? = null)

data class VerifyOtpRequest(val correo: String, val codigo: String, val proposito: String = "verificacion_cuenta")
data class VerifyOtpResponse(val success: Boolean = false, val data: VerifyOtpData? = null)

data class VerifyOtpData(
    val verificado: Boolean? = null,
    val proposito: String? = null,
    val mensaje: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: UserData? = null
)

data class GoogleLoginRequest(val idToken: String)

data class GoogleResponseData(
    val success: Boolean = false,
    val data: GoogleResponseContent? = null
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
data class RequestOtpResponse(val success: Boolean = false, val data: RequestOtpData? = null)
data class RequestOtpData(
    val mensaje: String? = null,
    val expiraEn: Long? = 0L
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenResponseWrapper(
    val success: Boolean = false,
    val data: RefreshTokenData? = null,
    val meta: MetaData? = null
)

data class RefreshTokenData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresIn: Long? = 0L,
    val tokenType: String? = null
)

data class MetaData(
    val timestamp: String? = null,
    val version: String? = null
)