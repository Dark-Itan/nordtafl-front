package com.example.nordtafl.features.profile.presentation.profile.viewmodels

data class ProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val nombre: String = "",
    val correo: String = "",
    val avatarUrl: String? = null,
    val isBiometricsEnabled: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isUploadingAvatar: Boolean = false,

    // ESTADOS DEL FLUJO DE ELIMINACIÓN
    val showDeleteAccountDialog: Boolean = false,

    // Estado de la petición de OTP
    val deleteOtpSent: Boolean = false,
    val isSendingOtp: Boolean = false,
    val deleteCooldownSeconds: Int = 0,

    // Estado de la validación del OTP
    val deleteOtpInput: String = "",
    val isVerifyingOtp: Boolean = false,
    val isOtpVerified: Boolean = false,
    val deleteOtpError: String? = null,

    // Estado de la eliminación final
    val isDeletingAccount: Boolean = false,
    val isAccountDeleted: Boolean = false,
    val confirmationToken: String? = null,
    val passwordChangedSuccess: Boolean = false,
    val nameUpdatedSuccess: Boolean = false
)