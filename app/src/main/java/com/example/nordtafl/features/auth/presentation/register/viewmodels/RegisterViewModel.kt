package com.example.nordtafl.features.auth.presentation.register.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import com.example.nordtafl.features.auth.domain.repository.GoogleAuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun resetState() { _uiState.update { RegisterUiState() } }

    fun onNombreChange(nombre: String) { _uiState.update { it.copy(nombre = nombre, errorMessage = null) } }
    fun onCorreoChange(correo: String) { _uiState.update { it.copy(correo = correo, errorMessage = null) } }
    fun onPasswordChange(password: String) { _uiState.update { it.copy(password = password, errorMessage = null) } }
    fun onAceptoTerminosChange(acepto: Boolean) { _uiState.update { it.copy(aceptoTerminos = acepto, errorMessage = null) } }

    fun register() {
        val currentState = _uiState.value

        // 1. Validar Términos PRIMERO (El mensaje es más directo)
        if (!currentState.aceptoTerminos) {
            _uiState.update { it.copy(errorMessage = "Debes aceptar los términos y condiciones para continuar") }
            return
        }

        // 2. Validar campos
        if (currentState.nombre.isBlank() || currentState.correo.isBlank() || currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, llena todos los campos") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(currentState.correo).matches()) {
            _uiState.update { it.copy(errorMessage = "El formato del correo no es válido") }
            return
        }
        if (currentState.password.length < 12) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 12 caracteres") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.register(currentState.nombre, currentState.correo, currentState.password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isRegisterSuccess = true) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Error de conexión") }
            }
        }
    }

    // --- NUEVA FUNCIÓN PARA GOOGLE ---
    fun validarTerminosParaGoogle(): Boolean {
        if (!_uiState.value.aceptoTerminos) {
            _uiState.update { it.copy(errorMessage = "Debes aceptar los términos y condiciones para usar Google") }
            return false
        }
        return true
    }

    fun loginWithGoogle(idToken: String) {
        if (idToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = "No se pudo obtener el token de Google") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.loginWithGoogle(idToken)

            result.onSuccess { authResult ->
                when (authResult) {
                    is GoogleAuthResult.RequiresVerification -> {
                        _uiState.update { it.copy(isLoading = false, correo = authResult.correo, isRegisterSuccess = true) }
                    }
                    is GoogleAuthResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, isRegisterSuccess = true) }
                    }
                }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }
}