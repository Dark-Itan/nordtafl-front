package com.example.nordtafl.features.history.presentation.historyList

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.history.data.datasource.HistoryRemoteDataSource
import com.example.nordtafl.features.history.data.datasource.SharedPreferencesHistoryLocalDataSource
import com.example.nordtafl.features.history.data.repository.HistoryRepositoryImpl
import com.example.nordtafl.features.history.domain.repository.HistoryLocalDataSource
import com.example.nordtafl.features.history.domain.repository.HistoryRepository
import com.example.nordtafl.features.history.domain.usecase.DismissHistoryMatchUseCase
import com.example.nordtafl.features.history.domain.usecase.DismissHistoryMatchUseCaseImpl
import com.example.nordtafl.features.history.domain.usecase.GetGameHistoryUseCase
import com.example.nordtafl.features.history.domain.usecase.GetGameHistoryUseCaseImpl

/**
 * Composition root del feature History. La infraestructura (Context,
 * TokenManager, DataSources y repositorio) se construye aquí, nunca dentro
 * del ViewModel.
 */
class HistoryViewModelFactory(
    private val context: Context,
    private val tokenManager: TokenManager,
    private val dataSource: HistoryRemoteDataSource
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            val localDataSource: HistoryLocalDataSource =
                SharedPreferencesHistoryLocalDataSource(context)

            val repository: HistoryRepository = HistoryRepositoryImpl(
                remoteDataSource = dataSource,
                localDataSource = localDataSource,
                preferences = tokenManager
            )

            val getGameHistory: GetGameHistoryUseCase = GetGameHistoryUseCaseImpl(repository)
            val dismissHistoryMatch: DismissHistoryMatchUseCase =
                DismissHistoryMatchUseCaseImpl(localDataSource)

            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(getGameHistory, dismissHistoryMatch) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
