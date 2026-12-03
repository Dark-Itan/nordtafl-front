package com.example.nordtafl.features.profile.domain.exception

import com.example.nordtafl.core.network.ApiException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * FASE 1 — Contrato del mapeo de errores a dominio.
 * Los UseCases (Fase 3) solo podrán propagar ProfileException.
 */
class ProfileExceptionTest {

    @Test
    fun `ApiException se mapea a Server conservando el detalle`() {
        val original = ApiException("La contraseña actual no coincide", "INVALID_PASSWORD")

        val mapped = original.toProfileException()

        assertTrue(mapped is ProfileException.Server)
        assertEquals("La contraseña actual no coincide", mapped.message)
        assertSame(original, (mapped as ProfileException.Server).apiException)
    }

    @Test
    fun `IOException se mapea a Network conservando la causa`() {
        val original = IOException("timeout")

        val mapped = original.toProfileException()

        assertTrue(mapped is ProfileException.Network)
        assertSame(original, mapped.cause)
    }

    @Test
    fun `una ProfileException se devuelve sin reenvolver`() {
        val original = ProfileException.Validation("El nombre no puede estar vacío")

        val mapped = original.toProfileException()

        assertSame(original, mapped)
    }

    @Test
    fun `una excepcion desconocida se mapea a Unexpected`() {
        val original = IllegalStateException("boom")

        val mapped = original.toProfileException()

        assertTrue(mapped is ProfileException.Unexpected)
        assertSame(original, mapped.cause)
    }
}
