package com.example.projectfinalfarmramiro.ui.screens.granjeros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.repository.GranjeroRepository
import com.example.projectfinalfarmramiro.ui.GranjeroDetailUiState
import com.example.projectfinalfarmramiro.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.initializer
import com.example.projectfinalfarmramiro.GranjaApp

class GranjeroDetailViewModel(
    private val id: Int,
    private val granjeroRepository: GranjeroRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GranjeroDetailUiState())
    val uiState: StateFlow<GranjeroDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            tokenManager.granjeroId.collect {sessionId ->
                _uiState.update {it.copy(isCurrentUser = sessionId == id)}
            }
        }
        load()
    }

    fun load(){
        viewModelScope.launch {
            _uiState.update { it.copy(granjero = UiState.Loading) }
            val nuevo = when(val result = granjeroRepository.getGranjero(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(
                    message = if(result.code == 404) "Este granjero ya no existe" else result.message,
                    code = result.code
                )
            }
            _uiState.update { it.copy(granjero = nuevo) }
        }
    }

    companion object {
        fun factory(id: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                GranjeroDetailViewModel(id, app.container.granjeroRepository, app.container.tokenManager)
            }
        }
    }
}
