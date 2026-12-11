package com.andura.home.presentation

import androidx.navigation3.runtime.NavKey

sealed interface HomeViewEvent {
    data class Navigate(val navKey: NavKey): HomeViewEvent
}
