package com.andura.movie.list.presentation

import androidx.navigation3.runtime.NavKey

sealed interface MovieListEvent {
    data class Navigate(val navKey: NavKey): MovieListEvent
}
