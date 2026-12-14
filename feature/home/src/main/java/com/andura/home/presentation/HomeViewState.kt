package com.andura.home.presentation

import com.andura.models.Movie
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

sealed interface HomeViewState {
    data object Loading: HomeViewState
    /** The row failed to load; it is hidden on the home screen. */
    data object Error: HomeViewState
    data class Content(
        val upcomingMovies: ImmutableList<Movie> = emptyList<Movie>().toImmutableList(),
        val bestMovies: ImmutableList<Movie> = emptyList<Movie>().toImmutableList(),
        val nowPlayingMovies: ImmutableList<Movie> = emptyList<Movie>().toImmutableList(),
        val discoverMovies: ImmutableList<Movie> = emptyList<Movie>().toImmutableList()
    ): HomeViewState
}

/** State while a row reloads: keep movies already on screen, otherwise show the loading row. */
internal fun HomeViewState.reloading(): HomeViewState =
    if (this is HomeViewState.Content) this else HomeViewState.Loading

/** State after a failed load: keep movies already on screen, otherwise the row has failed. */
internal fun HomeViewState.failed(): HomeViewState =
    if (this is HomeViewState.Content) this else HomeViewState.Error
