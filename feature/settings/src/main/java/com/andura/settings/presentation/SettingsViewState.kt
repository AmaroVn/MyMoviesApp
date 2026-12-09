package com.andura.settings.presentation

/** [darkMode] is the saved choice, or `null` when the user never chose (follow the system). */
data class SettingsViewState(val darkMode: Boolean? = null)
