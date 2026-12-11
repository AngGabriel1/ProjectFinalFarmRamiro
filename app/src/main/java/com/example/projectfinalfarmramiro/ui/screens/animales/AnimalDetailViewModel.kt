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
import com.example.projectfinalfarmramiro.ui.AnimalDetailUiState
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Detalle de animal: GET animales/{id}, PATCH toggle-active y DELETE animales/{id}.
 * El id llega por la clave de navegación (AnimalDetail(id)) a través del factory.
 */
class AnimalDetailViewModel(
    private val id: Int,
    private val repository: AnimalRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalDetailUiState())
    val uiState: StateFlow<AnimalDetailUiState> = _uiState.asStateFlow()

    // Eventos de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        fetch(showLoading = true)
        // Si se edita el animal en el formulario, el repositorio avisa y aquí se recarga
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change is AnimalChange.Saved) fetch(showLoading = false)
            }
        }
    }

    /** Carga inicial / Reintentar. */
    fun load() = fetch(showLoading = true)

    private fun fetch(showLoading: Boolean) {
        viewModelScope.launch {
            if (showLoading) _uiState.update { it.copy(animal = UiState.Loading) }
            when (val result = repository.getAnimal(id)) {
                is ApiResult.Success -> {
                    val miId = tokenManager.granjeroId.first()
                    _uiState.update {
                        it.copy(animal = UiState.Success(result.data), isOwner = miId != null && result.data.userId == miId)
                    }
                }
                is ApiResult.Error -> {
                    if (result.code == 401) tokenManager.clear()
                    if (!showLoading && _uiState.value.animal is UiState.Success) {
                        _messages.tryEmit(result.message)
                    } else {
                        val msg = if (result.code == 404) "Este animal ya no existe" else result.message
                        _uiState.update { it.copy(animal = UiState.Error(msg, result.code)) }
                    }
                }
            }
        }
    }

    /** PATCH animales/{id}/toggle-active */
    fun toggleActive() {
        viewModelScope.launch {
            when (val result = repository.toggleActive(id)) {
                is ApiResult.Success -> _messages.tryEmit(if (result.data.activo) "Animal activado" else "Animal desactivado")
                is ApiResult.Error -> _messages.tryEmit(result.message)
            }
        }
    }

    /** DELETE animales/{id}. Lo llama la pantalla después de confirmar en el diálogo. */
    fun delete() {
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(isDeleting = false, deleted = true) }
                is ApiResult.Error -> {
                    if (result.code == 401) tokenManager.clear()
                    _uiState.update { it.copy(isDeleting = false) }
                    _messages.tryEmit(result.message) // 403: "Este animal no es tuyo"
                }
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                AnimalDetailViewModel(id, app.container.animalRepository, app.container.tokenManager)
            }
        }
    }
}