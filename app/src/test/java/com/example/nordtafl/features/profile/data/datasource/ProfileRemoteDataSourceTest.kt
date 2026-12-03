package com.example.nordtafl.features.profile.data.datasource

import com.example.nordtafl.core.network.ApiException
import com.example.nordtafl.core.testing.httpError
import com.example.nordtafl.features.profile.data.FakeProfileApiService
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * FASE 1/2 — El DataSource traduce HttpException a ApiException con el mensaje
 * real del backend, traduce 401 a ProfileException.SessionExpired y deja pasar
 * el resto de errores sin convertirlos en `false` / `null`.
 */
class ProfileRemoteDataSourceTest {

    private val api = FakeProfileApiService()
    private val dataSource = ProfileRemoteDataSource(api)

    @Test
    fun `getProfile traduce HttpException a ApiException con el detalle del backend`() {
        api.failure = httpError(
            status = 400,
            detail = "Token inválido o expirado",
            code = "INVALID_TOKEN"
        )

        val exception = assertThrows(ApiException::class.java) {
            runBlocking { dataSource.getProfile("token") }
        }

        assertEquals("Token inválido o expirado", exception.detail)
        assertEquals("INVALID_TOKEN", exception.code)
    }

    @Test
    fun `un 401 se traduce a SessionExpired`() {
        api.failure = httpError(
            status = 401,
            detail = "Token expirado",
            code = "UNAUTHORIZED"
        )

        val exception = assertThrows(ProfileException.SessionExpired::class.java) {
            runBlocking { dataSource.getProfile("token") }
        }

        assertTrue(exception is ProfileException.SessionExpired)
    }

    @Test
    fun `changePassword traduce HttpException a ApiException en lugar de devolver false`() {
        api.failure = httpError(
            status = 400,
            detail = "La contraseña actual no coincide",
            code = "INVALID_PASSWORD"
        )

        val exception = assertThrows(ApiException::class.java) {
            runBlocking { dataSource.changePassword("token", "actual", "nueva") }
        }

        assertEquals("La contraseña actual no coincide", exception.detail)
        assertEquals("INVALID_PASSWORD", exception.code)
    }

    @Test
    fun `deleteAccount propaga IOException sin transformarla`() {
        api.failure = IOException("timeout")

        val exception = assertThrows(IOException::class.java) {
            runBlocking { dataSource.deleteAccount("token", "confirmation") }
        }

        assertEquals("timeout", exception.message)
    }

    @Test
    fun `un body de error no parseable cae en el mensaje generico`() {
        api.failure = HttpException(
            Response.error<Any>(500, "no-es-json".toResponseBody("text/plain".toMediaType()))
        )

        val exception = assertThrows(ApiException::class.java) {
            runBlocking { dataSource.getProfile("token") }
        }

        assertEquals("Error inesperado en el servidor", exception.detail)
    }

    @Test
    fun `changePassword exitoso no lanza y llega al servicio`() {
        runBlocking { dataSource.changePassword("token", "actual", "nueva") }

        assertEquals(1, api.changePasswordCalls)
    }

    @Test
    fun `verifyDeleteOtp devuelve la respuesta completa para que el repo decida`() {
        val response = runBlocking { dataSource.verifyDeleteOtp("vikingo@nordtafl.com", "123456") }

        assertTrue(response.success)
        assertEquals("confirmation-token", response.data.accessToken)
        assertEquals(1, api.verifyOtpCalls)
    }
}
