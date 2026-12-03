package com.example.nordtafl.core.testing

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/**
 * Construye un HttpException con el body de error real del backend,
 * para verificar el parseo de ApiErrorResponse sin MockWebServer.
 */
fun httpError(
    status: Int,
    detail: String,
    code: String? = null
): HttpException {
    val json = if (code == null) {
        """{"detail":"$detail","status":$status}"""
    } else {
        """{"detail":"$detail","code":"$code","status":$status}"""
    }
    return HttpException(
        Response.error<Any>(status, json.toResponseBody("application/json".toMediaType()))
    )
}
