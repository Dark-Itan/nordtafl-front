package com.example.nordtafl.features.auth.presentation.otp.viewmodels

data class OtpUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val timeLeft: Int = 299,
    val resendCooldown: Int = 0
)