package com.example.nordtafl.features.game.domain.model

data class MoveResult(
    val playerMove: MoveData,
    val botMove: MoveData? = null,
    val tablero: List<String>,
    val estado: String,
    val ganador: String?,
    val turnoActual: String
)