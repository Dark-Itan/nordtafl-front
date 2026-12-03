package com.example.nordtafl.features.history.domain.model

/**
 * Resultado de una partida tal y como lo expone el dominio.
 * El DTO trae "VICTORIA"/"DERROTA"; cualquier otro valor (o null) se mapea a
 * [UNKNOWN] para no romper la lista por un dato inesperado del backend.
 */
enum class MatchResult {
    VICTORY,
    DEFEAT,
    UNKNOWN;

    companion object {
        fun fromApi(value: String?): MatchResult = when (value?.trim()?.uppercase()) {
            "VICTORIA" -> VICTORY
            "DERROTA" -> DEFEAT
            else -> UNKNOWN
        }
    }
}

/**
 * Elemento de historial limpio de nulos, listo para la capa de presentación.
 */
data class GameHistoryItem(
    val id: String,
    val opponentName: String,
    val result: MatchResult,
    val date: String
)
