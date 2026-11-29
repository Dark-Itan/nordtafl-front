package com.example.nordtafl.features.auth.presentation.login.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkBiometricStatus()
    }

    fun resetState() {
        val biometricStatus = tokenManager.isBiometricEnabled()
        _uiState.update { LoginUiState(isBiometricEnabled = biometricStatus) }
    }

    fun checkBiometricStatus() {
        val enabled = tokenManager.isBiometricEnabled()
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    // --- LÓGICA DE LOGIN ---
    fun onCorreoChange(correo: String) { _uiState.update { it.copy(correo = correo, errorMessage = null) } }
    fun onPasswordChange(password: String) { _uiState.update { it.copy(password = password, errorMessage = null) } }

    fun login() {
        val currentState = _uiState.value

        if (currentState.correo.isBlank() || currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, llena todos los campos") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(currentState.correo).matches()) {
            _uiState.update { it.copy(errorMessage = "El formato del correo no es válido") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = authRepository.login(currentState.correo, currentState.password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Error de conexión") }
            }
        }
    }

    // LÓGICA DE LOGIN CON GOOGLE
    fun loginWithGoogle(idToken: String) {
        if (idToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = "No se pudo obtener el token de Google") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.loginWithGoogle(idToken)

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.message ?: "Error al iniciar con Google")
                }
            }
        }
    }

    //  login con biometría
    fun loginWithBiometric() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            // 1. Obtener refresh token de TokenManager (cifrado)
            val refreshToken = tokenManager.getRefreshToken()

            // 2. Si no hay refresh token, no hay sesión guardada
            if (refreshToken.isNullOrBlank()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No hay sesión guardada. Inicia sesión con tu correo."
                    )
                }
                return@launch
            }

            val result = authRepository.refreshToken(refreshToken)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { error ->
                tokenManager.clearTokens()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Sesión expirada. Inicia sesión de nuevo."
                    )
                }
            }
        }
    }
}