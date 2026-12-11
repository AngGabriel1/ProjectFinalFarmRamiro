package com.example.projectfinalfarmramiro.di

import android.content.Context
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.remote.NetworkModule
import com.example.projectfinalfarmramiro.data.repository.AnimalRepository
import com.example.projectfinalfarmramiro.data.repository.AuthRepository
import com.example.projectfinalfarmramiro.data.repository.GranjeroRepository
import com.example.projectfinalfarmramiro.data.repository.ProduccionRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)

    private val api: GranjaApiService = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val granjeroRepository = GranjeroRepository(api)
    val animalRepository = AnimalRepository(api)
    val produccionRepository = ProduccionRepository(api)
}