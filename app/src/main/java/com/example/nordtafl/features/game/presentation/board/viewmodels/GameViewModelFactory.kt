package com.example.nordtafl.features.game.presentation.board.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.network.RetrofitClient
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.game.data.datasource.GameRemoteDataSource
import com.example.nordtafl.features.game.data.repository.GameRepositoryImpl
import com.example.nordtafl.features.game.domain.repository.GameRepository

class GameViewModelFactory(
    private val tokenManager: TokenManager,
    private val gameId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            val dataSource = GameRemoteDataSource(RetrofitClient.gameApiService)
            val repository: GameRepository = GameRepositoryImpl(dataSource, tokenManager)
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository, gameId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}