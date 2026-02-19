package com.example.gamechecker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    companion object {
        val BACKEND_IP_KEY = stringPreferencesKey("backend_ip")
        const val DEFAULT_IP = "10.0.2.2:8080"
    }

    val backendIp: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[BACKEND_IP_KEY] ?: DEFAULT_IP
        }

    suspend fun saveBackendIp(ip: String) {
        context.dataStore.edit { preferences ->
            preferences[BACKEND_IP_KEY] = ip
        }
    }
}
