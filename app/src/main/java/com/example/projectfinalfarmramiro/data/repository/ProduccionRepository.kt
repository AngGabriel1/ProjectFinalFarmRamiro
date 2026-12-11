package com.example.projectfinalfarmramiro.data.repository

import com.example.projectfinalfarmramiro.data.safeApiCall
import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.remote.dto.ProduccionRequest
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateProduccionRequest

class ProduccionRepository(private val api: GranjaApiService) {
    suspend fun getProducciones(animalId: Int) = safeApiCall { api.getProducciones(animalId) }
    suspend fun getProduccion(id: Int) = safeApiCall { api.getProduccion(id) }
    suspend fun create(body: ProduccionRequest) = safeApiCall { api.createProduccion(body) }
    suspend fun update(id: Int, body: UpdateProduccionRequest) =
        safeApiCall { api.updateProduccion(id, body).produccion }
    suspend fun delete(id: Int) = safeApiCall { api.deleteProduccion(id) }
}

