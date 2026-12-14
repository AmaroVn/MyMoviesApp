package com.andura.home.presentation

import com.andura.models.Movie

/**
 * The home shows its full error screen only when nothing on it could load: every network row
 * failed and there are no saved favorites (which are local and still work offline). A single
 * failed row is just hidden.
 */
fun shouldShowHomeError(
    upcoming: HomeViewState,
    nowPlaying: HomeViewState,
    discover: HomeViewState,
    favorites: List<Movie>
): Boolean = favorites.isEmpty() &&
    listOf(upcoming, nowPlaying, discover).all { it is HomeViewState.Error }
