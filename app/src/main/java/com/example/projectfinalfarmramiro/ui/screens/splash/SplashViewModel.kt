package com.example.projectfinalfarmramiro.ui.screens.splash

import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectfinalfarmramiro.GranjaApp
import com.example.projectfinalfarmramiro.data.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import androidx.lifecycle.viewmodel.initializer

class SplashViewModel(authRepository: AuthRepository) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean?> = authRepository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    companion object {
        val factory = viewModelFactory {
            initializer {
                val app = [ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranjaApp
                SplashViewModel(app.container.authRepository)
            }
        }
    }
}
