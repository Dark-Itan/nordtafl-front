package com.example.nordtafl.features.splash.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.network.RetrofitClient
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.splash.data.datasource.SplashRemoteDataSource
import com.example.nordtafl.features.splash.data.repository.SplashRepositoryImpl
import com.example.nordtafl.features.splash.domain.repository.SplashRepository

class SplashViewModelFactory(
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SplashViewModel::class.java)) {
            // ✅ CORREGIDO: ahora usa profileApiService (no authApi)
            val dataSource = SplashRemoteDataSource(RetrofitClient.profileApiService)
            val repository: SplashRepository = SplashRepositoryImpl(dataSource, tokenManager)
            @Suppress("UNCHECKED_CAST")
            return SplashViewModel(repository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}