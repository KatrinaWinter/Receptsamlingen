package com.example.receptsamlingen.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.booleanPreferencesKey

private val Context.dataStore by preferencesDataStore(
    name = "user_preferences"
)

class UserPreferences(private val context: Context) {

    companion object {
        private val USER_NAME = stringPreferencesKey("user_name")

        private val HAS_VISITED = booleanPreferencesKey("has_visited")
    }

    val userName: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[USER_NAME]
        }

    val hasVisited: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[HAS_VISITED] ?: false
        }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME] = name
        }
    }

    suspend fun clearUserName() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_NAME)
        }
    }

    suspend fun saveVisited() {
        context.dataStore.edit { preferences ->
            preferences[HAS_VISITED] = true
        }
    }
}


