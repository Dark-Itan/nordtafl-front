package com.example.nordtafl.features.splash.presentation.viewmodels

enum class SplashDestination {
    NONE, LOBBY, LOGIN, TUTORIAL
}

data class SplashUiState(
    val destination: SplashDestination = SplashDestination.NONE
)