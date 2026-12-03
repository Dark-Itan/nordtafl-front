package com.example.nordtafl.features.profile.domain.exception

import com.example.nordtafl.core.network.ApiException
import java.io.IOException

/**
 * Errores tipados del feature Profile (AGENTS.md §2 y §3).
 *
 * Regla: la capa Data NUNCA decide el mensaje que ve el usuario; solo traduce
 * HttpException -> ApiException. El mapeo a mensaje de dominio ocurre aquí,
 * en el dominio, y la UI se limita a pintar `message`.
 */
sealed class ProfileException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    /** Datos inválidos detectados por un *Validator (Fase 3). */
    class Validation(message: String) : ProfileException(message)

    /** No hay token guardado o el backend respondió 401. */
    class SessionExpired : ProfileException("Tu sesión expiró. Vuelve a iniciar sesión.")

    /** Fallo de conectividad: el servidor no es alcanzable. */
    class Network(cause: Throwable? = null) :
        ProfileException("No pudimos conectar con el servidor. Revisa tu conexión.", cause)

    /** El backend respondió un error con detalle real (mensaje de negocio). */
    class Server(val apiException: ApiException) : ProfileException(apiException.detail, apiException)

    /** Cualquier fallo no clasificado. */
    class Unexpected(
        message: String = "Ocurrió un error inesperado. Inténtalo de nuevo.",
        cause: Throwable? = null
    ) : ProfileException(message, cause)
}

/**
 * Traduce cualquier Throwable a la jerarquía de dominio.
 * Es la única puerta de entrada de errores a los UseCases (Fase 3).
 */
fun Throwable.toProfileException(): ProfileException = when (this) {
    is ProfileException -> this
    is ApiException -> ProfileException.Server(this)
    is IOException -> ProfileException.Network(this)
    else -> ProfileException.Unexpected(cause = this)
}
