package com.example.nordtafl.features.auth.presentation.otp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class OtpViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState())
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    // Temporizador del OTP
    fun startOtpTimer() {
        viewModelScope.launch {
            _uiState.update { it.copy(timeLeft = 299, resendCooldown = 60) }

            // Hilo para el temporizador del OTP
            while (_uiState.value.timeLeft > 0) {
                delay(1000L)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
        }

        // Hilo independiente para el contador de reenvío
        viewModelScope.launch {
            while (_uiState.value.resendCooldown > 0) {
                delay(1000L)
                _uiState.update { it.copy(resendCooldown = it.resendCooldown - 1) }
            }
        }
    }

    // Verificar OTP
    fun verifyOtp(correo: String, codigo: String) {
        if (codigo.length != 6) {
            _uiState.update { it.copy(errorMessage = "El código debe tener exactamente 6 dígitos") }
            return
        }
        if (!codigo.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "El código solo puede contener números") }
            return
        }
        if (correo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "No se encontró el correo electrónico") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.verifyOtp(correo, codigo)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Código incorrecto") }
            }
        }
    }

    // Reenviar OTP (Con manejo de 429)
    fun resendOtp(correo: String) {
        // Si ya está en cooldown, no hacemos nada
        if (_uiState.value.resendCooldown > 0) {
            return
        }
        if (correo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "No se encontró el correo electrónico") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val result = authRepository.requestOtp(correo, "verificacion_cuenta")
                result.onSuccess {
                    // Éxito: Activamos el contador y reiniciamos el temporizador
                    _uiState.update { it.copy(isLoading = false, resendCooldown = 60, timeLeft = 299) }
                    startCooldownTimer()
                }.onFailure { error ->
                    // Si el backend devuelve un 429 (Rate Limiting), también activamos el contador
                    if (error is HttpException && error.code() == 429) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Espera un momento antes de pedir otro código.", resendCooldown = 60) }
                        startCooldownTimer()
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Error al reenviar el código") }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error de conexión") }
            }
        }
    }

    // Función auxiliar para el contador de 60 segundos
    private fun startCooldownTimer() {
        viewModelScope.launch {
            while (_uiState.value.resendCooldown > 0) {
                delay(1000L)
                _uiState.update { it.copy(resendCooldown = it.resendCooldown - 1) }
            }
        }
    }
}