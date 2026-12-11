package com.example.projectfinalfarmramiro.data.repository

import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.remote.dto.StoreProduccionRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateProduccionRequest
import com.example.projectfinalfarmramiro.data.safeApiCall

class ProduccionRepository(private val api: GranjaApiService) {
    suspend fun getProducciones(animalId: Int) = safeApiCall { api.getProduccionesDeAnimal(animalId) }
    suspend fun getProduccion(id: Int) = safeApiCall { api.getProduccion(id) }
    suspend fun create(body: StoreProduccionRequest) = safeApiCall { api.storeProduccion(body) }
    suspend fun update(id: Int, body: UpdateProduccionRequest) =
        safeApiCall { api.updateProduccion(id, body).produccion }
    suspend fun delete(id: Int) = safeApiCall { api.deleteProduccion(id) }
}