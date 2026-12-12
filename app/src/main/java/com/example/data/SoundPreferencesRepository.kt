package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.gamePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "duygu_carki_prefs"
)

class SoundPreferencesRepository(private val context: Context) {

    private val soundEnabledKey = booleanPreferencesKey("sound_enabled")

    val soundEnabledFlow: Flow<Boolean> = context.gamePrefsDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs -> prefs[soundEnabledKey] ?: true }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gamePrefsDataStore.edit { prefs ->
            prefs[soundEnabledKey] = enabled
        }
    }
}
