package com.example.projectfinalfarmramiro.data.remote

import com.example.projectfinalfarmramiro.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface GranjaApiService {

    @POST("register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("logout")
    suspend fun logout(): Response<MessageResponse>

    // granjeros
    @GET("granjeros")
    suspend fun getGranjeros(): Response<List<GranjeroDto>>

    @GET("granjeros/{id}")
    suspend fun getGranjero(@Path("id") id: Int): Response<GranjeroDto>

    @PUT("granjeros/{id}")
    suspend fun updateGranjero(
        @Path("id") id: Int,
        @Body body: UpdateGranjeroRequest,
    ): Response<GranjeroResponse>

    @DELETE("granjeros/{id}")
    suspend fun deleteGranjero(@Path("id") id: Int): Response<MessageResponse>

    // animales
    @GET("animales")
    suspend fun getAnimales(): Response<List<AnimalDto>>

    @POST("animales")
    suspend fun storeAnimal(@Body body: StoreAnimalRequest): Response<AnimalDto>

    @GET("animales/obtener-peso/{orden}")
    suspend fun getAnimalesPorPeso(@Path("orden") orden: String): Response<List<AnimalDto>>

    @GET("animales/{id}")
    suspend fun getAnimal(@Path("id") id: Int): Response<AnimalDto>

    @PUT("animales/{id}")
    suspend fun updateAnimal(
        @Path("id") id: Int,
        @Body body: UpdateAnimalRequest,
    ): Response<AnimalResponse>

    @DELETE("animales/{id}")
    suspend fun deleteAnimal(@Path("id") id: Int): Response<MessageResponse>

    @PATCH("animales/{id}/toggle-active")
    suspend fun toggleAnimalActive(@Path("id") id: Int): Response<AnimalResponse>

    // producciones
    @GET("animales/{id}/producciones")
    suspend fun getProduccionesDeAnimal(@Path("id") animalId: Int): Response<List<ProduccionDto>>

    @POST("producciones")
    suspend fun storeProduccion(@Body body: StoreProduccionRequest): Response<ProduccionDto>

    @GET("producciones/{id}")
    suspend fun getProduccion(@Path("id") id: Int): Response<ProduccionDto>

    @PUT("producciones/{id}")
    suspend fun updateProduccion(
        @Path("id") id: Int,
        @Body body: UpdateProduccionRequest,
    ): Response<ProduccionResponse>

    @DELETE("producciones/{id}")
    suspend fun deleteProduccion(@Path("id") id: Int): Response<MessageResponse>
}