package com.andura.data.settings

import kotlinx.coroutines.flow.Flow

/** User preferences stored on the device. */
interface SettingsLocalDataSource {
    /** The saved dark mode choice, or `null` when the user never chose (follow the system). */
    val darkMode: Flow<Boolean?>

    suspend fun setDarkMode(enabled: Boolean)
}
