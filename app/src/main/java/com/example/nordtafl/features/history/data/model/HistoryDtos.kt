package com.example.nordtafl.features.history.data.model

/*
 * DTOs de red (Gson) para el historial de partidas.
 *
 * Campos nullable con default para tolerar respuestas incompletas:
 * Gson instancia los objetos sin llamar al constructor, por lo que un campo
 * ausente llega como null aunque el tipo sea no-null (AGENTS.md §5).
 * El Repositorio es quien mapea null -> valor por defecto de dominio.
 */

data class HistoryResponse(
    val success: Boolean = false,
    val data: List<HistoryItemData>? = null
)

data class HistoryItemData(
    val id: String? = null,
    val oponenteNombre: String? = null,
    val resultado: String? = null,
    val fecha: String? = null
)
