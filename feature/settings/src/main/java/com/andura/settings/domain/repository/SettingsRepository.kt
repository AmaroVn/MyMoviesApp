package com.andura.settings.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** The saved dark mode choice, or `null` to follow the system. */
    val darkMode: Flow<Boolean?>

    suspend fun setDarkMode(enabled: Boolean)
}
