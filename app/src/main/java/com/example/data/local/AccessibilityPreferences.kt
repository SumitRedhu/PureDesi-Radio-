package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.accessibilityDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tarang_accessibility_prefs"
)

class AccessibilityPreferences(private val context: Context) {

    private val seniorModeKey = booleanPreferencesKey("senior_mode_enabled")

    val isSeniorModeFlow: Flow<Boolean> = context.accessibilityDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[seniorModeKey] ?: false
        }

    suspend fun setSeniorMode(enabled: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[seniorModeKey] = enabled
        }
    }
}
