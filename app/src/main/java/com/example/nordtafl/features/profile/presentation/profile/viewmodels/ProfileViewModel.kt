package com.example.nordtafl.features.profile.presentation.profile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.domain.repository.AuthRepository
import com.example.nordtafl.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // Leemos el estado local de biometría al iniciar
        val localBiometric = tokenManager.isBiometricEnabled()
        _uiState.update { it.copy(isBiometricsEnabled = localBiometric) }
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val profile = repository.getProfile()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        nombre = profile.nombre,
                        correo = profile.correo,
                        avatarUrl = profile.avatarUrl,
                        // Mantenemos la preferencia local por ahora o sincronizamos
                        isBiometricsEnabled = tokenManager.isBiometricEnabled()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateName(nuevoNombre: String) {
        if (nuevoNombre.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El nombre no puede estar vacío") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val success = repository.updateProfile(nuevoNombre)
            if (success) {
                _uiState.update { it.copy(isLoading = false, nombre = nuevoNombre, nameUpdatedSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al actualizar el nombre") }
            }
        }
    }

    fun toggleBiometrics(enabled: Boolean) {
        viewModelScope.launch {
            try {
                // Guardamos en SharedPreferences (TokenManager)
                tokenManager.saveBiometricStatus(enabled)
                // Llamamos al repositorio (opcional según la regla, pero mantenemos consistencia)
                repository.toggleBiometrics(enabled)
                // Actualizamos UI
                _uiState.update { it.copy(isBiometricsEnabled = enabled) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al cambiar biometría") }
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray, fileName: String) {
        _uiState.update { it.copy(isUploadingAvatar = true) }
        viewModelScope.launch {
            try {
                val nuevaUrl = repository.uploadAvatar(bytes, fileName)
                if (nuevaUrl != null) {
                    _uiState.update { it.copy(isUploadingAvatar = false, avatarUrl = nuevaUrl) }
                } else {
                    _uiState.update { it.copy(isUploadingAvatar = false, errorMessage = "Error al subir el avatar") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isUploadingAvatar = false, errorMessage = e.message) }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        _uiState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            val result = authRepository.logout()
            if (result.isSuccess) {
                onLoggedOut()
            } else {
                _uiState.update { it.copy(isLoggingOut = false, errorMessage = "Error al cerrar sesión") }
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        if (currentPassword.isBlank() || newPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Llena todos los campos") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val success = repository.changePassword(currentPassword, newPassword)
            if (success) {
                _uiState.update { it.copy(isLoading = false, passwordChangedSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Contraseña actual incorrecta") }
            }
        }
    }

    // --- MÉTODOS DEL FLUJO DE ELIMINACIÓN ---

    fun showDeleteDialog() {
        _uiState.update {
            it.copy(
                showDeleteAccountDialog = true,
                errorMessage = null,
                deleteOtpError = null,
                isOtpVerified = false,
                confirmationToken = null
            )
        }
    }

    fun hideDeleteDialog() {
        _uiState.update {
            it.copy(
                showDeleteAccountDialog = false,
                deleteOtpInput = "",
                errorMessage = null,
                deleteOtpError = null
            )
        }
        resetDeleteState()
    }

    fun onDeleteOtpChanged(otp: String) {
        val filtered = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(deleteOtpInput = filtered, deleteOtpError = null) }
    }

    fun requestDeleteOtp() {
        if (_uiState.value.deleteCooldownSeconds > 0 || _uiState.value.isSendingOtp) return

        _uiState.update { it.copy(isSendingOtp = true, deleteOtpError = null, errorMessage = null) }
        viewModelScope.launch {
            try {
                val success = repository.requestDeleteOtp(_uiState.value.correo)
                if (success) {
                    _uiState.update { it.copy(isSendingOtp = false, deleteOtpSent = true) }
                    startCooldownTimer()
                } else {
                    _uiState.update { it.copy(isSendingOtp = false, deleteOtpError = "Error al enviar OTP") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSendingOtp = false, deleteOtpError = e.message) }
            }
        }
    }

    fun verifyDeleteOtp() {
        val otp = _uiState.value.deleteOtpInput
        if (otp.length != 6) {
            _uiState.update { it.copy(deleteOtpError = "El código debe tener 6 dígitos") }
            return
        }

        _uiState.update { it.copy(isVerifyingOtp = true, deleteOtpError = null) }
        viewModelScope.launch {
            try {
                val confirmationToken = repository.verifyDeleteOtp(_uiState.value.correo, otp)
                if (confirmationToken != null) {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            isOtpVerified = true,
                            confirmationToken = confirmationToken,
                            deleteOtpError = null
                        )
                    }
                } else {
                    _uiState.update { it.copy(isVerifyingOtp = false, deleteOtpError = "Código OTP inválido") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isVerifyingOtp = false, deleteOtpError = e.message) }
            }
        }
    }

    fun confirmDeleteAccount(onDeleted: () -> Unit) {
        val token = _uiState.value.confirmationToken
        if (token.isNullOrBlank()) {
            _uiState.update { it.copy(deleteOtpError = "Debes verificar el OTP primero") }
            return
        }

        _uiState.update { it.copy(isDeletingAccount = true, deleteOtpError = null) }
        viewModelScope.launch {
            try {
                val success = repository.deleteAccount(token)
                if (success) {
                    _uiState.update { it.copy(isDeletingAccount = false, isAccountDeleted = true) }
                    onDeleted()
                } else {
                    _uiState.update { it.copy(isDeletingAccount = false, deleteOtpError = "Error al eliminar la cuenta") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isDeletingAccount = false, deleteOtpError = e.message) }
            }
        }
    }

    fun resetDeleteState() {
        _uiState.update {
            it.copy(
                deleteOtpSent = false,
                deleteCooldownSeconds = 0,
                deleteOtpInput = "",
                deleteOtpError = null,
                isOtpVerified = false,
                confirmationToken = null
            )
        }
    }

    fun resetSuccessStates() {
        _uiState.update { it.copy(passwordChangedSuccess = false, nameUpdatedSuccess = false) }
    }

    private fun startCooldownTimer() {
        viewModelScope.launch {
            for (i in 30 downTo 1) {
                _uiState.update { it.copy(deleteCooldownSeconds = i) }
                delay(1000)
            }
            _uiState.update { it.copy(deleteCooldownSeconds = 0) }
        }
    }
}