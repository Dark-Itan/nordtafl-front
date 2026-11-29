package com.example.nordtafl.features.auth.presentation.register.viewmodels

data class RegisterUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val aceptoTerminos: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegisterSuccess: Boolean = false
)