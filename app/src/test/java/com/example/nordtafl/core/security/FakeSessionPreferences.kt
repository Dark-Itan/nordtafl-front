package com.example.nordtafl.core.security

/**
 * Fake de SessionPreferences para tests de repositorios en JVM puro.
 * Evita depender de TokenManager (Context + EncryptedSharedPreferences).
 */
class FakeSessionPreferences : SessionPreferences {

    var accessToken: String? = "test-token"
    var biometricEnabled = false

    var saveBiometricResult = true
    val savedBiometricValues = mutableListOf<Boolean>()

    override suspend fun getAccessToken(): String? = accessToken

    override fun isBiometricEnabled(): Boolean = biometricEnabled

    override suspend fun saveBiometricStatus(enabled: Boolean): Boolean {
        savedBiometricValues += enabled
        if (!saveBiometricResult) return false
        biometricEnabled = enabled
        return true
    }
}
