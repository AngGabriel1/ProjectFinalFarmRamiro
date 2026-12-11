package com.example.projectfinalfarmramiro.data

import com.google.gson.Gson
import com.example.projectfinalfarmramiro.data.remote.dto.ApiErrorResponse
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val code: Int?, // null = sin conexión
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: HttpException) {
    val body = e.response()?.errorBody()?.string()
    val parsed = runCatching { Gson().fromJson(body, ApiErrorResponse::class.java) }.getOrNull()
    // ApiErrorResponse ya lee "message" o "messages" (alternate en @SerializedName)
    val serverMessage = parsed?.message
    val message = when (e.code()) {
        401 -> serverMessage?.takeIf { it != "Unauthenticated." } ?: "Sesión expirada, inicia sesión de nuevo"
        403 -> serverMessage ?: "No tienes permiso para esta acción"
        404 -> serverMessage ?: "Recurso no encontrado"
        422 -> serverMessage ?: "Revisa los datos del formulario"
        429 -> "Demasiados intentos, espera un minuto"
        else -> "Error del servidor (${e.code()})"
    }
    ApiResult.Error(e.code(), message, parsed?.errors.orEmpty())
} catch (e: IOException) {
    ApiResult.Error(null, "Sin conexión con el servidor. Revisa tu red o la URL.")
}