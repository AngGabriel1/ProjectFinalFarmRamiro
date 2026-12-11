package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.remote.dto.StoreProduccionRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateProduccionRequest
import com.example.projectfinalfarmramiro.data.repository.ProduccionRepository
import com.example.projectfinalfarmramiro.ui.ProduccionUiState
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Producción de un animal: GET animales/{id}/producciones, POST/PUT/DELETE producciones. */
class ProduccionViewModel(
    private val animalId: Int,
    private val repository: ProduccionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProduccionUiState())
    val uiState: StateFlow<ProduccionUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(producciones = UiState.Loading, errorMessage = null) }
            val nuevo = when (val result = repository.getProducciones(animalId)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
            _uiState.update { it.copy(producciones = nuevo) }
        }
    }

    /** id == null -> registrar una nueva; id != null -> editar esa producción. */
    fun save(id: Int?, tipo: String, cantidad: Double) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (id == null) {
                repository.create(StoreProduccionRequest(animalId = animalId, tipo = tipo, cantidad = cantidad))
            } else {
                repository.update(id, UpdateProduccionRequest(tipo = tipo, cantidad = cantidad))
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.update { state ->
                    val list = state.producciones
                    if (list is UiState.Success) state.copy(producciones = UiState.Success(list.data.filterNot { it.id == id }))
                    else state
                }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    companion object {
        fun factory(animalId: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                ProduccionViewModel(animalId, app.container.produccionRepository)
            }
        }
    }
}
