package com.example.projectfinalfarmramiro.ui.screens.profile

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateGranjeroRequest
import com.example.projectfinalfarmramiro.data.repository.AuthRepository
import com.example.projectfinalfarmramiro.data.repository.GranjeroRepository
import com.example.projectfinalfarmramiro.ui.ProfileUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val granjeroRepository: GranjeroRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Mensajes de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
    }

    /** GET granjeros/{miId}: carga el perfil y precarga el formulario. */
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val id = tokenManager.granjeroId.first()
            if (id == null) {
                closeSession()
                return@launch
            }
            when (val result = granjeroRepository.getGranjero(id)) {
                is ApiResult.Success -> showGranjero(result.data)
                is ApiResult.Error -> {
                    if (result.code == 401) closeSession()
                    else _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onNombreChange(value: String) =
        _uiState.update { it.copy(nombre = value, errorMessage = null, fieldErrors = it.fieldErrors - "nombre") }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, errorMessage = null, fieldErrors = it.fieldErrors - "email") }

    fun onGranjaChange(value: String) =
        _uiState.update { it.copy(granja = value, errorMessage = null, fieldErrors = it.fieldErrors - "granja") }

    /** PUT granjeros/{id}: ApiGranja pide los tres campos. */
    fun save() {
        val current = _uiState.value
        val granjero = current.granjero ?: return
        if (current.isSaving || !current.hasChanges) return

        val errors = mutableMapOf<String, List<String>>()
        if (current.nombre.isBlank()) errors["nombre"] = listOf("El nombre es obligatorio")
        if (!Patterns.EMAIL_ADDRESS.matcher(current.email.trim()).matches()) errors["email"] = listOf("Ingresa un email válido")
        if (current.granja.isBlank()) errors["granja"] = listOf("Escribe el nombre de tu granja")
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val body = UpdateGranjeroRequest(
            nombre = current.nombre.trim(),
            email = current.email.trim(),
            granja = current.granja.trim(),
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
            when (val result = granjeroRepository.updateGranjero(granjero.id, body)) {
                is ApiResult.Success -> {
                    // El PUT no trae el conteo de animales: se conserva el anterior
                    showGranjero(result.data.copy(animalesCount = result.data.animalesCount ?: granjero.animalesCount))
                    _messages.tryEmit("Cambios guardados")
                }
                is ApiResult.Error -> {
                    if (result.code == 401) closeSession()
                    else _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = result.fieldErrors,
                            errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                        )
                    }
                }
            }
        }
    }

    /** POST logout: aunque falle (sin red), AuthRepository borra el token local. */
    fun logout() {
        if (_uiState.value.sessionClosed) return
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    /** DELETE granjeros/{id}: borra la cuenta y sus animales, y vuelve a Login. */
    fun deleteAccount() {
        val granjero = _uiState.value.granjero ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = granjeroRepository.deleteGranjero(granjero.id)) {
                is ApiResult.Success -> {
                    _messages.tryEmit("Tu cuenta y tus animales fueron eliminados")
                    delay(1800) // que se alcance a ver el aviso
                    closeSession()
                }
                is ApiResult.Error -> {
                    if (result.code == 401) closeSession()
                    else {
                        _uiState.update { it.copy(isSaving = false) }
                        _messages.tryEmit(result.message)
                    }
                }
            }
        }
    }

    private fun showGranjero(granjero: GranjeroDto) {
        _uiState.update {
            it.copy(
                granjero = granjero,
                nombre = granjero.nombre,
                email = granjero.email,
                granja = granjero.granja.orEmpty(),
                isLoading = false,
                isSaving = false,
                errorMessage = null,
                fieldErrors = emptyMap(),
            )
        }
    }

    private suspend fun closeSession() {
        tokenManager.clear()
        _uiState.update { it.copy(isLoading = false, isSaving = false, sessionClosed = true) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                ProfileViewModel(app.container.granjeroRepository, app.container.authRepository, app.container.tokenManager)
            }
        }
    }
}
