package com.example.nordtafl.features.game.domain.model

data class GameState(
    val id: String,
    val jugadorDefensor: String,
    val jugadorAtacante: String?,
    val estado: String,
    val turnoActual: String,
    val tableroTamano: Int,
    val tablero: List<String> = emptyList()
)