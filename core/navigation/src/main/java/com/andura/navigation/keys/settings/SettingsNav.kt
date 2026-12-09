package com.andura.navigation.keys.settings

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface SettingsNav : NavKey {
    @Serializable data object Settings : SettingsNav
}
