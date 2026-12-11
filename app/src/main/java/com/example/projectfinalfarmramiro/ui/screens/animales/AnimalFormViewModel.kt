package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.remote.dto.StoreAnimalRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateAnimalRequest
import com.example.projectfinalfarmramiro.data.repository.AnimalRepository
import com.example.projectfinalfarmramiro.ui.AnimalFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// animalId == null -> create a new animal
// animalId != null -> edit that animal
class AnimalFormViewModel(
    private val animalId: Int?,
    private val repository: AnimalRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalFormUiState())
    val uiState: StateFlow<AnimalFormUiState> = _uiState.asStateFlow()

    init {
        if (animalId != null) loadAnimal()
    }

    // GET /api/animales/{id}
    fun loadAnimal() {
        val id = animalId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAnimal(id)) {
                is ApiResult.Success -> {
                    val animal = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            original = animal,
                            nombre = animal.nombre,
                            especie = animal.especie,
                            raza = animal.raza.orEmpty(),
                            edad = animal.edad,
                            peso = animal.peso?.let { w -> if (w % 1.0 == 0.0) w.toInt().toString() else w.toString() }.orEmpty(),
                            activo = animal.activo,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNameChange(value: String) =
        _uiState.update { it.copy(nombre = value, fieldErrors = it.fieldErrors - "nombre", errorMessage = null) }

    fun onSpeciesChange(value: String) =
        _uiState.update { it.copy(especie = value, fieldErrors = it.fieldErrors - "especie", errorMessage = null) }

    fun onBreedChange(value: String) =
        _uiState.update { it.copy(raza = value, fieldErrors = it.fieldErrors - "raza", errorMessage = null) }

    fun onAgeChange(value: Int) =
        _uiState.update { it.copy(edad = value.coerceIn(0, 30), fieldErrors = it.fieldErrors - "edad") }

    fun onWeightChange(value: String) =
        _uiState.update { it.copy(peso = value.filter { c -> c.isDigit() || c == '.' || c == ',' }, fieldErrors = it.fieldErrors - "peso") }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || !state.hasChanges) return

        val name = state.nombre.trim()
        val breed = state.raza.trim().ifBlank { null }
        val weight = state.pesoDouble

        val errors = buildMap<String, List<String>> {
            if (name.isBlank()) put("nombre", listOf("El nombre es obligatorio"))
            if (state.peso.isNotBlank() && (weight == null || weight < 0)) put("peso", listOf("Escribe un peso válido"))
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val result = if (animalId == null) {
                repository.create(StoreAnimalRequest(name, state.especie, breed, state.edad, weight, state.activo))
            } else {
                repository.update(animalId, UpdateAnimalRequest(name, state.especie, breed, state.edad, weight, state.activo))
            }
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, savedAnimalId = result.data.id) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        fieldErrors = result.fieldErrors,
                        errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                    )
                }
            }
        }
    }

    companion object {
        fun factory(animalId: Int?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                AnimalFormViewModel(animalId, app.container.animalRepository)
            }
        }
    }
}