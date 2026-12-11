package com.example.projectfinalfarmramiro.data.remote

import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalResponse
import com.example.projectfinalfarmramiro.data.remote.dto.AuthResponse
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroResponse
import com.example.projectfinalfarmramiro.data.remote.dto.LoginRequest
import com.example.projectfinalfarmramiro.data.remote.dto.MessageResponse
import com.example.projectfinalfarmramiro.data.remote.dto.ProduccionDto
import com.example.projectfinalfarmramiro.data.remote.dto.ProduccionResponse
import com.example.projectfinalfarmramiro.data.remote.dto.RegisterRequest
import com.example.projectfinalfarmramiro.data.remote.dto.StoreAnimalRequest
import com.example.projectfinalfarmramiro.data.remote.dto.StoreProduccionRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateAnimalRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateGranjeroRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateProduccionRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Endpoints de ApiGranja. Rutas relativas a BASE_URL (http://10.0.2.2:8000/api/) y SIN "/" inicial.
 * Igual que en la práctica anterior, cada función devuelve el objeto directo (sin Response<...>):
 * así un 401/403/404/422 lanza HttpException y safeApiCall lo convierte en ApiResult.Error.
 */
interface GranjaApiService {

    // ---- Autenticación ----
    @POST("register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("login")    suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("logout")   suspend fun logout(): MessageResponse

    // ---- Granjeros ----
    @GET("granjeros")
    suspend fun getGranjeros(): List<GranjeroDto>

    @GET("granjeros/{id}")
    suspend fun getGranjero(@Path("id") id: Int): GranjeroDto

    @PUT("granjeros/{id}")
    suspend fun updateGranjero(@Path("id") id: Int, @Body body: UpdateGranjeroRequest): GranjeroResponse

    @DELETE("granjeros/{id}")
    suspend fun deleteGranjero(@Path("id") id: Int): MessageResponse

    // ---- Animales ----
    @GET("animales")
    suspend fun getAnimales(): List<AnimalDto>

    @POST("animales")
    suspend fun storeAnimal(@Body body: StoreAnimalRequest): AnimalDto

    @GET("animales/obtener-peso/{orden}")
    suspend fun getAnimalesPorPeso(@Path("orden") orden: String): List<AnimalDto>

    @GET("animales/{id}")
    suspend fun getAnimal(@Path("id") id: Int): AnimalDto

    @PUT("animales/{id}")
    suspend fun updateAnimal(@Path("id") id: Int, @Body body: UpdateAnimalRequest): AnimalResponse

    @DELETE("animales/{id}")
    suspend fun deleteAnimal(@Path("id") id: Int): MessageResponse

    @PATCH("animales/{id}/toggle-active")
    suspend fun toggleAnimalActive(@Path("id") id: Int): AnimalResponse

    // ---- Producciones ----
    @GET("animales/{id}/producciones")
    suspend fun getProduccionesDeAnimal(@Path("id") animalId: Int): List<ProduccionDto>

    @POST("producciones")
    suspend fun storeProduccion(@Body body: StoreProduccionRequest): ProduccionDto

    @GET("producciones/{id}")
    suspend fun getProduccion(@Path("id") id: Int): ProduccionDto

    @PUT("producciones/{id}")
    suspend fun updateProduccion(@Path("id") id: Int, @Body body: UpdateProduccionRequest): ProduccionResponse

    @DELETE("producciones/{id}")
    suspend fun deleteProduccion(@Path("id") id: Int): MessageResponse
}
