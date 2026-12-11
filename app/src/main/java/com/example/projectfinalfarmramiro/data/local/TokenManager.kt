package com.example.projectfinalfarmramiro.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager(private val context: Context) {
    private val TOKEN = stringPreferencesKey("token")
    private val GRANJERO_ID = intPreferencesKey("granjero_id")

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val granjeroId: Flow<Int?> = context.dataStore.data.map { it[GRANJERO_ID] }

    suspend fun save(token: String, granjeroId: Int) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[GRANJERO_ID] = granjeroId
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}