package com.example.nordtafl.features.history.presentation.historyList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nordtafl.features.history.domain.model.GameHistoryItem
import com.example.nordtafl.features.history.domain.usecase.DismissHistoryMatchUseCase
import com.example.nordtafl.features.history.domain.usecase.GetGameHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de Historial.
 *
 * Solo conoce el UseCase: ni TokenManager ni Retrofit ni Android llegan aquí
 * (AGENTS.md §2).
 */
class HistoryViewModel(
    private val getGameHistory: GetGameHistoryUseCase,
    private val dismissHistoryMatch: DismissHistoryMatchUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    fun loadHistory(limit: Int = 20) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            getGameHistory(limit)
                .onSuccess { items ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            matches = items.map { it.toUiModel() }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = error.message
                                ?: "No se pudo cargar el historial de partidas"
                        )
                    }
                }
        }
    }

    /**
     * Borrado persistente: el UseCase guarda el ID en SharedPreferences y,
     * si tiene éxito, se quita la partida del StateFlow.
     */
    fun dismissMatch(id: String) {
        viewModelScope.launch {
            dismissHistoryMatch(id)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(matches = state.matches.filterNot { it.id == id })
                    }
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        state.copy(
                            errorMessage = error.message
                                ?: "No se pudo ocultar la partida"
                        )
                    }
                }
        }
    }

    fun retry() = loadHistory()
}

private fun GameHistoryItem.toUiModel(): HistoryMatch = HistoryMatch(
    id = id,
    opponentName = opponentName,
    result = result,
    date = date
)
