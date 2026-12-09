package com.andura.mymoviesapp.presentation.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andura.data.settings.SettingsLocalDataSource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel

sealed interface AppThemeState {
    /** The saved choice hasn't been read yet: draw nothing, so no wrong-theme frame shows. */
    data object Loading : AppThemeState

    /** [darkMode] is the saved choice, or `null` to follow the system. */
    data class Ready(val darkMode: Boolean?) : AppThemeState
}

@KoinViewModel
class AppThemeViewModel(dataSource: SettingsLocalDataSource) : ViewModel() {
    val state: StateFlow<AppThemeState> = dataSource.darkMode
        .map<Boolean?, AppThemeState> { AppThemeState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeState.Loading)
}
