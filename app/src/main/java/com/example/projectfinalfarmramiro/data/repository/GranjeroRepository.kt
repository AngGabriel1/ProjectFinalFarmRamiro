package com.example.projectfinalfarmramiro.data.repository

import com.example.projectfinalfarmramiro.data.safeApiCall
import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.remote.dto.UpdateGranjeroRequest

class GranjeroRepository(private val api: GranjaApiService) {
    suspend fun getGranjeros() = safeApiCall { api.getGranjeros() }
    suspend fun getGranjero(id: Int) = safeApiCall { api.getGranjero(id) }
    suspend fun updateGranjero(id: Int, body: UpdateGranjeroRequest) =
        safeApiCall { api.updateGranjero(id, body).granjero }
    suspend fun deleteGranjero(id: Int) = safeApiCall { api.deleteGranjero(id) }
}
