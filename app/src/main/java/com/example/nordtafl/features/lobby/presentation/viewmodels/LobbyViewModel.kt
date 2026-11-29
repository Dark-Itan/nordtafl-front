package com.example.nordtafl.features.lobby.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.features.lobby.domain.repository.LobbyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LobbyViewModel(
    private val lobbyRepository: LobbyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LobbyUiState())
    val uiState: StateFlow<LobbyUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val profile = lobbyRepository.getUserProfile()
                _uiState.update { it.copy(isLoading = false, userProfile = profile) }
            } catch (e: Exception) {
                Log.e("LobbyViewModel", "Error cargando perfil", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sesión expirada. Inicia sesión de nuevo.") }
            }
        }
    }

    fun findMatch() {
        _uiState.update { it.copy(isSearchingMatch = true, errorMessage = null, matchmakingMessage = null) }

        viewModelScope.launch {
            try {
                val result = lobbyRepository.findMatch()

                if (result.gameId != null) {
                    // Hay partida, navegamos (el diálogo se cierra al navegar)
                    _uiState.update { it.copy(isSearchingMatch = false, gameIdToStart = result.gameId) }
                } else {
                    // Si el backend no devolvió gameId (pero tampoco error),
                    // significa que nos dejó en cola. Mantenemos el diálogo abierto.
                    _uiState.update { it.copy(matchmakingMessage = "Buscando oponente...") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSearchingMatch = false, errorMessage = e.message ?: "Error al buscar partida") }
            }
        }
    }

    fun cancelSearch() {
        _uiState.update { it.copy(isSearchingMatch = false, matchmakingMessage = null) }
    }
}