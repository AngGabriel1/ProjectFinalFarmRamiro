package com.example.projectfinalfarmramiro.data.repository

import com.example.projectfinalfarmramiro.data.safeApiCall
import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.local.TokenManager
import com.example.projectfinalfarmramiro.data.remote.dto.AuthResponse
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.data.remote.dto.LoginRequest
import com.example.projectfinalfarmramiro.data.remote.dto.RegisterRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: GranjaApiService,
    private val tokenManager: TokenManager,
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { !it.isNullOrBlank() }

    suspend fun login(email: String, password: String): ApiResult<GranjeroDto> =
        guardarSesion(safeApiCall { api.login(LoginRequest(email, password)) })

    suspend fun register(request: RegisterRequest): ApiResult<GranjeroDto> =
        guardarSesion(safeApiCall { api.register(request) })

    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenManager.clear()
    }

    private suspend fun guardarSesion(result: ApiResult<AuthResponse>): ApiResult<GranjeroDto> =
        when (result) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.token, result.data.usuario.id)
                ApiResult.Success(result.data.usuario)
            }
            is ApiResult.Error -> result
        }
}
