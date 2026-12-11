package com.example.projectfinalfarmramiro.ui

import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.data.remote.dto.ProduccionDto

/** Estado de las pantallas que cargan datos de la API. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>
}

// Splash
enum class SplashDestino { CARGANDO, LOGIN, INICIO }

// Login
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    val isLoggedIn: Boolean = false, // true => navegar a Mis animales
)

// Registro (la confirmación de contraseña solo se revisa en la app)
data class RegisterUiState(
    val nombre: String = "",
    val email: String = "",
    val granja: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
)

// Mis animales
data class AnimalListUiState(
    val animales: UiState<List<AnimalDto>> = UiState.Loading,
    val filtroEspecie: String? = null, // null = todos
    val isRefreshing: Boolean = false,
)

// Nuevo y editar animal
data class AnimalFormUiState(
    val nombre: String = "",
    val especie: String = "vaca",
    val raza: String = "",
    val edad: Int = 0,
    val peso: String = "",
    val activo: Boolean = true,
    val original: AnimalDto? = null, // null = animal nuevo
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    val savedAnimalId: Int? = null,
) {
    val isEdit: Boolean get() = original != null
    val pesoDouble: Double? get() = peso.replace(',', '.').toDoubleOrNull()
    val hasChanges: Boolean
        get() = original == null ||
                nombre.trim() != original.nombre ||
                especie != original.especie ||
                raza.trim() != original.raza.orEmpty() ||
                edad != original.edad ||
                pesoDouble != original.peso ||
                activo != original.activo
}

// Detalle de animal
data class AnimalDetailUiState(
    val animal: UiState<AnimalDto> = UiState.Loading,
    val isOwner: Boolean = false,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
)

// Sección de producción
data class ProduccionUiState(
    val producciones: UiState<List<ProduccionDto>> = UiState.Loading,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

// Granjeros
data class GranjeroListUiState(
    val granjeros: UiState<List<GranjeroDto>> = UiState.Loading,
    val currentUserId: Int? = null,
    val isRefreshing: Boolean = false,
)

// Detalle de granjero
data class GranjeroDetailUiState(
    val granjero: UiState<GranjeroDto> = UiState.Loading,
    val isCurrentUser: Boolean = false,
)

// Perfil
data class ProfileUiState(
    val granjero: GranjeroDto? = null,
    val nombre: String = "",
    val email: String = "",
    val granja: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    val sessionClosed: Boolean = false,
) {
    val hasChanges: Boolean
        get() = granjero != null &&
                (nombre.trim() != granjero.nombre || email.trim() != granjero.email || granja.trim() != granjero.granja.orEmpty())
}
