package com.example.projectfinalfarmramiro.ui.screens.auth

import androidx.lifecycle.ViewModel
import com.example.projectfinalfarmramiro.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

    fun onPasswordChange(nuevaPassword: String){
        _uiState.update { it.copy(password = nuevaPassword, fieldErrors = it.fieldErrors - "password", errorMenssage = null) }
    }

    fun onPasswordConfirmationChange(nuevaConfirmationPassword: String){
        _uiState.update { it.copy(passwordConfirmation = nuevaConfirmationPassword, fieldErrors = it.fieldErrors - "Confirmation Password", errorMenssage = null) }
    }
}
