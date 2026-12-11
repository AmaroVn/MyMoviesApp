package com.andura.navigation.keys.home

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface HomeNav: NavKey {
    @Serializable data object Home : HomeNav
}
