package com.example.projectfinalfarmramiro.ui.screens.granjeros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.repository.GranjeroRepository
import com.example.projectfinalfarmramiro.ui.GranjeroListUiState
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Granjeros: GET granjeros. Marca con "Tú" al granjero con sesión. */
class GranjeroListViewModel(
    private val repository: GranjeroRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GranjeroListUiState())
    val uiState: StateFlow<GranjeroListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            tokenManager.granjeroId.collect { id -> _uiState.update { it.copy(currentUserId = id) } }
        }
        load()
    }

    /** Carga inicial / Reintentar. */
    fun load() = fetch(showLoading = true)

    /** Pull to refresh. */
    fun refresh() = fetch(showLoading = false)

    private fun fetch(showLoading: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                if (showLoading) it.copy(granjeros = UiState.Loading) else it.copy(isRefreshing = true)
            }
            when (val result = repository.getGranjeros()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(granjeros = UiState.Success(result.data), isRefreshing = false)
                }
                is ApiResult.Error -> {
                    if (result.code == 401) tokenManager.clear()
                    _uiState.update {
                        // En pull to refresh fallido se conserva la lista que ya había
                        if (!showLoading && it.granjeros is UiState.Success) it.copy(isRefreshing = false)
                        else it.copy(granjeros = UiState.Error(result.message, result.code), isRefreshing = false)
                    }
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                GranjeroListViewModel(app.container.granjeroRepository, app.container.tokenManager)
            }
        }
    }
}
