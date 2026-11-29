package com.example.nordtafl.features.profile.presentation.profile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nordtafl.core.network.RetrofitClient
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.datasource.AuthRemoteDataSource
import com.example.nordtafl.features.auth.data.repository.AuthRepositoryImpl
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import com.example.nordtafl.features.profile.data.datasource.ProfileRemoteDataSource
import com.example.nordtafl.features.profile.data.repository.ProfileRepositoryImpl
import com.example.nordtafl.features.profile.domain.repository.ProfileRepository

class ProfileViewModelFactory(
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            // DataSource de profile (usa profileApiService)
            val profileDataSource = ProfileRemoteDataSource(RetrofitClient.profileApiService)
            val profileRepository: ProfileRepository = ProfileRepositoryImpl(profileDataSource, tokenManager)

            // DataSource de auth (para logout)
            val authDataSource = AuthRemoteDataSource(RetrofitClient.authApiService)
            val authRepository: AuthRepository = AuthRepositoryImpl(authDataSource, tokenManager)

            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(profileRepository, authRepository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}