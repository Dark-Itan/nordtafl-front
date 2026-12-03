package com.example.nordtafl.core.security

/**
 * Abstracción de las preferencias de sesión que necesitan los repositorios.
 *
 * Existe para que la capa Data dependa de un contrato y no de TokenManager
 * (infraestructura Android con Context). Esto permite testear los repositorios
 * en JVM puro sin mocks de clases finales.
 */
interface SessionPreferences {

    suspend fun getAccessToken(): String?

    fun isBiometricEnabled(): Boolean

    /**
     * Persiste la preferencia local de biometría.
     * @return true si la escritura se completó correctamente.
     */
    suspend fun saveBiometricStatus(enabled: Boolean): Boolean
}
