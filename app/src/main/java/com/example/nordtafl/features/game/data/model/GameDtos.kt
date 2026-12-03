package com.example.nordtafl.features.game.data.model

data class MatchmakingResponse(val success: Boolean, val data: MatchmakingData)

data class MatchmakingData(val game: GameData)

data class GameResponseData(val success: Boolean, val data: GameData)

data class GameData(
    val id: String,
    val jugadorDefensor: String,
    val jugadorAtacante: String?,
    val estado: String,
    val turnoActual: String,
    val tableroTamano: Int,
    val tablero: List<String>? = null
)

data class MoveRequest(val origen: String, val destino: String)

data class MoveResponseData(
    val success: Boolean,
    val data: MoveData
)

data class MoveData(
    val id: String,
    val numeroMovimiento: Int,
    val bando: String,
    val origen: String,
    val destino: String,
    val tablero: List<String>? = null,
    val botMove: BotMoveData? = null,
    val estado: String? = null,
    val ganador: String? = null,
    val turnoActual: String? = null
)

data class BotMoveData(
    val origen: String,
    val destino: String
)