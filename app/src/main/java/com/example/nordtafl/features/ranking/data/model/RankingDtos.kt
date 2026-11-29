package com.example.nordtafl.features.ranking.data.model

import com.example.nordtafl.features.auth.data.model.MetaData

data class RankingResponse(
    val success: Boolean,
    val data: List<RankingEntryData>,
    val meta: MetaData? = null
)

data class RankingEntryData(
    val rank: Int,
    val userId: String,
    val nombre: String,
    val elo: Int,
    val avatarUrl: String? = null
)