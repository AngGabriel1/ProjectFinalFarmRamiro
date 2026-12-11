package com.example.projectfinalfarmramiro.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.repository.AuthRepository
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import androidx.lifecycle.viewmodel.initializer
import com.example.projectfinalfarmramiro.data.remote.dto.RegisterRequest
data class RegisterUistate(
    val nombre: String = "",
    val email: String = "",
    val granja: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMenssage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUistate())
    val uiState : StateFlow<RegisterUistate> = _uiState.asStateFlow()

    fun onNomberChange(nuevoNombre: String) =
        _uiState.update { it.copy(nombre = nuevoNombre, fieldErrors = it.fieldErrors - "nombre", errorMenssage = null) }

    fun onEmailChange(nuevoEmail: String) =
        _uiState.update { it.copy(email = nuevoEmail, fieldErrors = it.fieldErrors - "email", errorMenssage = null) }

    fun onGranjaChange(nuevaGranja: String) =
        _uiState.update { it.copy(granja = nuevaGranja, fieldErrors = it.fieldErrors - "granja", errorMenssage = null) }

    fun onPasswordChange(nuevaPassword: String){
        _uiState.update { it.copy(password = nuevaPassword, fieldErrors = it.fieldErrors - "password", errorMenssage = null) }
    }

    fun onPasswordConfirmationChange(nuevaConfirmationPassword: String){
        _uiState.update { it.copy(passwordConfirmation = nuevaConfirmationPassword, fieldErrors = it.fieldErrors - "Confirmation Password", errorMenssage = null) }
    }

    fun register(){
        val state = _uiState.value
        if(state.isLoading) return

        val nombre = state.nombre.trim()
        val email = state.email.trim()

        val errors = buildMap {
            if(nombre.isBlank()) put("nombre", "campo vacio")
            else if(nombre.length > 255) put("nombre", "Maximo 255 caracteres")
            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()) put("email", "Escribe un correo valido")
            if(state.password.isBlank()) put("password", "campo vacio")
            if(state.password != state.passwordConfirmation) put("password_confirmation", "Las contraseñas no coinciden")
        }

        if(errors.isNotEmpty()){
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMenssage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = RegisterRequest(
                nombre = nombre,
                email = email,
                granja = state.granja.trim().ifEmpty { "Mi granja" },
                password = state.password
            )

            when(val result = authRepository.register(request)){
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                is ApiResult.Error -> _uiState.update {
                    val apiErrors = result.fieldErrors.mapValues{(_, msgs) -> msgs.first()}
                    it.copy(
                        isLoading = false,
                        fieldErrors = apiErrors,
                        errorMenssage = if(apiErrors.isEmpty()) result.message else null
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}

