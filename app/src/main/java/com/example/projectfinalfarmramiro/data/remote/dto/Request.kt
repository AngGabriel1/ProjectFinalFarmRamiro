package com.example.projectfinalfarmramiro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val nombre: String,
    val email: String,
    val granja: String? = null,
    val password: String,
)

data class UpdateGranjeroRequest(
    val nombre: String,
    val email: String,
    val granja: String,
)

data class StoreAnimalRequest(
    val nombre: String,
    val especie: String,
    val raza: String? = null,
    val edad: Int,
    val peso: Double? = null,
    val activo: Boolean = true,
)

data class UpdateAnimalRequest(
    val nombre: String,
    val especie: String,
    val raza: String? = null,
    val edad: Int,
    val peso: Double? = null,
    val activo: Boolean? = null,
)

data class StoreProduccionRequest(
    @SerializedName("animal_id") val animalId: Int,
    val tipo: String,
    val cantidad: Double,
)

data class UpdateProduccionRequest(
    val tipo: String,
    val cantidad: Double,
)
