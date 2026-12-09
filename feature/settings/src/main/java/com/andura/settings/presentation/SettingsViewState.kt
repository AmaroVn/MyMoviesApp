package com.andura.settings.presentation

/**
 * [darkMode] is the saved choice, or `null` when the user never chose (follow the system).
 * [isLoaded] is false until the saved choice is read, so the switch never shows a guess.
 */
data class SettingsViewState(
    val darkMode: Boolean? = null,
    val isLoaded: Boolean = false
)
