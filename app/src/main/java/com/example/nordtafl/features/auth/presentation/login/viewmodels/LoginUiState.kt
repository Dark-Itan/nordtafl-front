package com.example.nordtafl.features.auth.presentation.login.viewmodels

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isBiometricEnabled: Boolean = false
)