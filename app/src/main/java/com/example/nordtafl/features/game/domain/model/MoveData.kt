package com.example.nordtafl.features.game.domain.model

data class MoveData(
    val id: String,
    val numeroMovimiento: Int,
    val bando: String,
    val origen: String,
    val destino: String
)