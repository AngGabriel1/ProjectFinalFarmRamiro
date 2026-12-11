package com.example.projectfinalfarmramiro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GranjeroDto(
    val id: Int,
    val nombre: String,
    val email: String,
    val granja: String? = null,
    @SerializedName("animales_count") val animalesCount: Int? = null,
    val animales: List<AnimalDto>? = null,
)

data class AnimalDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val nombre: String,
    val especie: String,
    val raza: String? = null,
    val edad: Int,
    val peso: Double? = null,
    val activo: Boolean = true,
    val user: GranjeroDto? = null,
    val producciones: List<ProduccionDto>? = null,
)

data class ProduccionDto(
    val id: Int,
    @SerializedName("animal_id") val animalId: Int,
    val tipo: String,
    val cantidad: Double,
    @SerializedName("created_at") val createdAt: String? = null,
    val animal: AnimalDto? = null,
)

data class AuthResponse(
    val usuario: GranjeroDto,
    val token: String,
)

data class GranjeroResponse(
    val messages: String,
    val granjero: GranjeroDto,
)

data class AnimalResponse(
    val messages: String,
    val animal: AnimalDto,
)

data class ProduccionResponse(
    val messages: String,
    val produccion: ProduccionDto,
)
//agarra  errores en logoin 401 y 422
data class MessageResponse(
    @SerializedName("messages", alternate = ["message"]) val message: String,
)

data class ApiErrorResponse(
    @SerializedName("message", alternate = ["messages"]) val message: String,
    val errors: Map<String, List<String>>? = null,
)