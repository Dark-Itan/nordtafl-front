package com.example.nordtafl.features.history.presentation.historyList

import com.example.nordtafl.features.history.domain.model.MatchResult

/**
 * Item de historial tal y como lo consume la UI (sin nulos).
 *
 * Nota: se reutiliza el enum [MatchResult] del dominio para no duplicar
 * el mismo concepto en dos capas.
 */
data class HistoryMatch(
    val id: String,
    val opponentName: String,
    val result: MatchResult,
    val date: String
)

/**
 * Estado único de la pantalla de historial (AGENTS.md §3).
 */
data class HistoryUiState(
    val matches: List<HistoryMatch> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
