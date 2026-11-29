package com.example.nordtafl.features.splash.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.splash.domain.repository.SplashRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel(
    private val splashRepository: SplashRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            // 1. Esperamos 2 segundos (El tiempo que se ve el Dragón)
            delay(2000L)

            // 2. Validamos si el token es real (preguntando al backend)
            val isTokenValid = splashRepository.validateSession()

            if (isTokenValid) {
                _uiState.update { it.copy(destination = SplashDestination.LOBBY) }
            } else {
                // 3. Si el token no sirve, vemos si ya pasó el tutorial
                val isOnboardingDone = tokenManager.isOnboardingCompleted()
                if (isOnboardingDone) {
                    _uiState.update { it.copy(destination = SplashDestination.LOGIN) }
                } else {
                    _uiState.update { it.copy(destination = SplashDestination.TUTORIAL) }
                }
            }
        }
    }
}