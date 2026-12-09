package com.andura.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single
internal class SettingsLocalDataSourceImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsLocalDataSource {

    override val darkMode: Flow<Boolean?> = dataStore.data.map { it[DarkModeKey] }

    override suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[DarkModeKey] = enabled }
    }

    private companion object {
        val DarkModeKey = booleanPreferencesKey("dark_mode")
    }
}
