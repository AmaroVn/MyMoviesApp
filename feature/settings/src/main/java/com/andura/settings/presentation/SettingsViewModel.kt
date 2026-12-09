package com.andura.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andura.settings.domain.usecases.ObserveDarkModeUseCase
import com.andura.settings.domain.usecases.SetDarkModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import java.io.IOException

@KoinViewModel
class SettingsViewModel(
    observeDarkMode: ObserveDarkModeUseCase,
    private val setDarkMode: SetDarkModeUseCase
) : ViewModel() {

    val viewState: StateFlow<SettingsViewState> = observeDarkMode()
        .map { SettingsViewState(darkMode = it, isLoaded = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsViewState())

    fun dispatchAction(action: SettingsViewAction) {
        when (action) {
            is SettingsViewAction.DarkModeToggled -> viewModelScope.launch {
                // A failed save keeps the previous choice; the switch keeps showing what's stored.
                try {
                    setDarkMode(action.enabled)
                } catch (_: IOException) {
                }
            }
        }
    }
}
