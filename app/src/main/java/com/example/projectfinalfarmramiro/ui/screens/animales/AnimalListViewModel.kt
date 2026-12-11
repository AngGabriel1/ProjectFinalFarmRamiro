package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.repository.AnimalChange
import com.example.projectfinalfarmramiro.data.repository.AnimalRepository
import com.example.projectfinalfarmramiro.ui.AnimalListUiState
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Mis animales: GET animales.
 * Igual que la lista de Pokémon de la práctica anterior: carga, pull to refresh,
 * y escucha los cambios del repositorio para recargar sin "devolver resultados" entre pantallas.
 */
class AnimalListViewModel(
    private val repository: AnimalRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalListUiState())
    val uiState: StateFlow<AnimalListUiState> = _uiState.asStateFlow()

    // Eventos de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    is AnimalChange.Saved -> fetch(showLoading = false)
                    is AnimalChange.Deleted -> removeLocal(change.id)
                }
            }
        }
    }

    /** Carga inicial / Reintentar. */
    fun load() = fetch(showLoading = true)

    /** Pull to refresh: conserva la lista visible mientras recarga. */
    fun refresh() = fetch(showLoading = false)

    /** Filtro por especie (null = todas). Se aplica en la pantalla, no vuelve a pedir a la API. */
    fun onFiltroChange(especie: String?) {
        _uiState.update { it.copy(filtroEspecie = especie) }
    }

    private fun fetch(showLoading: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                if (showLoading) it.copy(animales = UiState.Loading) else it.copy(isRefreshing = true)
            }
            when (val result = repository.getMisAnimales()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(animales = UiState.Success(result.data), isRefreshing = false)
                }
                is ApiResult.Error -> {
                    if (result.code == 401) tokenManager.clear() // la navegación regresa a Login
                    val hadList = _uiState.value.animales is UiState.Success
                    if (!showLoading && hadList) {
                        _messages.tryEmit(result.message)
                        _uiState.update { it.copy(isRefreshing = false) }
                    } else {
                        _uiState.update {
                            it.copy(animales = UiState.Error(result.message, result.code), isRefreshing = false)
                        }
                    }
                }
            }
        }
    }

    private fun removeLocal(id: Int) = _uiState.update { state ->
        val list = state.animales
        if (list is UiState.Success) state.copy(animales = UiState.Success(list.data.filterNot { it.id == id }))
        else state
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                AnimalListViewModel(app.container.animalRepository, app.container.tokenManager)
            }
        }
    }
}