package com.example.nordtafl.features.auth.presentation.otp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.datasource.AuthRemoteDataSource
import com.example.nordtafl.features.auth.data.repository.AuthRepositoryImpl
import com.example.nordtafl.features.auth.domain.repository.AuthRepository

class OtpViewModelFactory(
    private val tokenManager: TokenManager,
    private val dataSource: AuthRemoteDataSource
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OtpViewModel::class.java)) {
            val repository: AuthRepository = AuthRepositoryImpl(dataSource, tokenManager)
            @Suppress("UNCHECKED_CAST")
            return OtpViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}