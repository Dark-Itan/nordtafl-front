package com.example.nordtafl.features.history.data.datasource

import android.content.Context
import com.example.nordtafl.features.history.domain.repository.HistoryLocalDataSource

/**
 * Guarda en SharedPreferences el conjunto de IDs de partidas que el usuario
 * ha descartado. Se usa `commit()` (no `apply()`) para que el borrado sobreviva
 * incluso si la app se cierra justo después del swipe.
 */
class SharedPreferencesHistoryLocalDataSource(
    context: Context
) : HistoryLocalDataSource {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun getDismissedIds(): Set<String> =
        preferences.getStringSet(KEY_DISMISSED_IDS, emptySet())?.toSet() ?: emptySet()

    override suspend fun saveDismissedId(id: String) {
        if (id.isBlank()) return

        val updated = getDismissedIds().toMutableSet().apply { add(id) }
        val saved = preferences.edit()
            .putStringSet(KEY_DISMISSED_IDS, updated)
            .commit()

        if (!saved) {
            throw IllegalStateException("No se pudo guardar la partida ocultada")
        }
    }

    private companion object {
        const val PREFS_NAME = "history_prefs"
        const val KEY_DISMISSED_IDS = "dismissed_match_ids"
    }
}
