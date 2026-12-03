package com.example.nordtafl.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) : SessionPreferences {

    companion object {
        private const val PREFS_NAME = "secure_auth_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    private val securePrefs: SharedPreferences? by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveTokens(accessToken: String?, refreshToken: String?) {
        val editor = securePrefs?.edit() ?: return
        accessToken?.let { editor.putString(KEY_ACCESS_TOKEN, it) }
        refreshToken?.let { editor.putString(KEY_REFRESH_TOKEN, it) }
        editor.commit()
    }

    override suspend fun getAccessToken(): String? {
        return try {
            securePrefs?.getString(KEY_ACCESS_TOKEN, null)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getRefreshToken(): String? {
        return try {
            securePrefs?.getString(KEY_REFRESH_TOKEN, null)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun clearTokens() {
        try {
            securePrefs?.edit()
                ?.remove(KEY_ACCESS_TOKEN)
                ?.remove(KEY_REFRESH_TOKEN)
                ?.commit()
        } catch (e: Exception) {

        }
    }

    suspend fun saveOnboardingCompleted() {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun isOnboardingCompleted(): Boolean {
        return context.dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }.first()
    }

    /**
     * Persiste la preferencia de biometría.
     * @return false si el almacenamiento seguro no está disponible o falla la escritura.
     */
    override suspend fun saveBiometricStatus(enabled: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            val editor = securePrefs?.edit() ?: return@withContext false
            try {
                editor.putBoolean(KEY_BIOMETRIC_ENABLED, enabled).commit()
            } catch (e: Exception) {
                false
            }
        }

    override fun isBiometricEnabled(): Boolean {
        return securePrefs?.getBoolean(KEY_BIOMETRIC_ENABLED, false) ?: false
    }
}
