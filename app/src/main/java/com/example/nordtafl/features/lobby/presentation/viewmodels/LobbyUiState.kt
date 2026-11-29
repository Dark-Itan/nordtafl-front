package com.example.nordtafl.features.lobby.presentation.viewmodels

import com.example.nordtafl.features.lobby.domain.repository.UserProfile

data class LobbyUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userProfile: UserProfile? = null,
    val isSearchingMatch: Boolean = false,
    val gameIdToStart: String? = null,
    val matchmakingMessage: String? = null,
    val isLoggingOut: Boolean = false
)