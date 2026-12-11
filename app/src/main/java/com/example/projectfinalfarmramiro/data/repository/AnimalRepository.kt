package com.example.projectfinalfarmramiro.data.repository

import com.example.projectfinalfarmramiro.data.safeApiCall
import com.example.projectfinalfarmramiro.data.remote.GranjaApiService
import com.example.projectfinalfarmramiro.data.ApiResult
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface AnimalChange {
    data object Saved : AnimalChange
    data class Deleted(val id: Int) : AnimalChange
}

class AnimalRepository(private val api: GranjaApiService) {
    private val _changes = MutableSharedFlow<AnimalChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<AnimalChange> = _changes.asSharedFlow()

    suspend fun getMisAnimales() = safeApiCall { api.getAnimales() }
    suspend fun getPorPeso(orden: String) = safeApiCall { api.getAnimalesPorPeso(orden) } // "asc" o "desc"
    suspend fun getAnimal(id: Int) = safeApiCall { api.getAnimal(id) }

    suspend fun create(body: AnimalRequest) = safeApiCall { api.createAnimal(body) }.notificar(AnimalChange.Saved)

    suspend fun update(id: Int, body: AnimalRequest) =
        safeApiCall { api.updateAnimal(id, body).animal }.notificar(AnimalChange.Saved)

    suspend fun toggleActive(id: Int) =
        safeApiCall { api.toggleActive(id).animal }.notificar(AnimalChange.Saved)

    suspend fun delete(id: Int) = safeApiCall { api.deleteAnimal(id) }.notificar(AnimalChange.Deleted(id))

    private fun <T> ApiResult<T>.notificar(change: AnimalChange) = also {
        if (it is ApiResult.Success) _changes.tryEmit(change)
    }
}

