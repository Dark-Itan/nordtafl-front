package com.example.nordtafl.features.ranking.presentation.leaderboard.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.ranking.data.datasource.RankingRemoteDataSource
import com.example.nordtafl.features.ranking.data.repository.RankingRepositoryImpl
import com.example.nordtafl.features.ranking.domain.repository.RankingRepository

class RankingViewModelFactory(
    private val tokenManager: TokenManager,
    private val dataSource: RankingRemoteDataSource
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RankingViewModel::class.java)) {
            val repository: RankingRepository = RankingRepositoryImpl(dataSource, tokenManager)
            @Suppress("UNCHECKED_CAST")
            return RankingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}