package com.example.nordtafl.features.lobby.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.network.RetrofitClient
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.lobby.data.datasource.LobbyRemoteDataSource
import com.example.nordtafl.features.lobby.data.repository.LobbyRepositoryImpl
import com.example.nordtafl.features.lobby.domain.repository.LobbyRepository

class LobbyViewModelFactory(
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LobbyViewModel::class.java)) {
            val dataSource = LobbyRemoteDataSource(
                authApiService = RetrofitClient.authApiService,
                profileApiService = RetrofitClient.profileApiService,
                gameApiService = RetrofitClient.gameApiService
            )
            val repository: LobbyRepository = LobbyRepositoryImpl(dataSource, tokenManager)
            @Suppress("UNCHECKED_CAST")
            return LobbyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}