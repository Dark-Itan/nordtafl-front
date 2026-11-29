package com.example.nordtafl.features.ranking.presentation.leaderboard.viewmodels

import com.example.nordtafl.features.ranking.domain.model.RankingEntry

data class RankingUiState(
    val entries: List<RankingEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)