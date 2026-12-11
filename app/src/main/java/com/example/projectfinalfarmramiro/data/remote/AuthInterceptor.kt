package com.example.projectfinalfarmramiro.data.remote

import com.example.projectfinalfarmramiro.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega a TODA petición:
 *  - Accept: application/json  (para que Laravel responda JSON y no HTML)
 *  - Authorization: Bearer {token}  (solo si hay sesión guardada)
 * Si la API responde 401 (fuera del login) borra el token y la navegación regresa a Login.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
            .build()
        val response = chain.proceed(request)
        if (response.code == 401 && !request.url.encodedPath.endsWith("login")) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
