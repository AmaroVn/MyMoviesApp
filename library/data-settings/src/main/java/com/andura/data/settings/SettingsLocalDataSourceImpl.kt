package com.andura.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import java.io.IOException

@Single
internal class SettingsLocalDataSourceImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsLocalDataSource {

    override val darkMode: Flow<Boolean?> = dataStore.data
        // A failed read must not crash the app or leave it waiting: fall back to the system.
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[DarkModeKey] }

    override suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[DarkModeKey] = enabled }
    }

    private companion object {
        val DarkModeKey = booleanPreferencesKey("dark_mode")
    }
}
