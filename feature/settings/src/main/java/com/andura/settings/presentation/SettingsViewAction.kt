package com.andura.settings.presentation

sealed interface SettingsViewAction {
    data class DarkModeToggled(val enabled: Boolean) : SettingsViewAction
}
