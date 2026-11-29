package com.example.nordtafl.features.ranking.domain.model

data class RankingEntry(
    val rank: Int,
    val userId: String,
    val nombre: String,
    val elo: Int,
    val avatarUrl: String? = null
)