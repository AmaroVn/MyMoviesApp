package com.andura.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andura.home.domain.usecases.ObserveFavoriteMoviesUseCase
import com.andura.home.presentation.HomeViewAction
import com.andura.home.presentation.HomeViewEvent
import com.andura.models.Movie
import com.andura.navigation.keys.movie.FeatureName
import com.andura.navigation.keys.movie.MovieNav
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

/** The "My Favorites" home row. Follows the database live; an empty list means the row is hidden. */
@KoinViewModel
class FavoriteMoviesViewModel(
    observeFavorites: ObserveFavoriteMoviesUseCase,
) : ViewModel() {

    /** Saved favorites, or `null` until they have been read for the first time. */
    val viewState: StateFlow<ImmutableList<Movie>?> = observeFavorites()
        .map { it.toImmutableList() }
        // If favorites can't be read, show no row rather than crash home.
        .catch { emit(persistentListOf()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _event = MutableSharedFlow<HomeViewEvent>()
    val event: SharedFlow<HomeViewEvent> = _event.asSharedFlow()

    fun dispatchAction(action: HomeViewAction) {
        when (action) {
            is HomeViewAction.MovieClicked -> emitEvent(
                MovieNav.MovieDetail(
                    title = action.movie.title ?: "",
                    rating = "%.1f".format(action.movie.voteAverage),
                    year = action.movie.releaseDate ?: "",
                    duration = "",
                    synopsis = action.movie.overview ?: "",
                    backdropUrl = action.movie.backdropPath ?: "",
                    movie = action.movie,
                )
            )
            HomeViewAction.SeeAllMoviesClicked -> emitEvent(MovieNav.MovieList(FeatureName.FAVORITE_MOVIES.name))
        }
    }

    private fun emitEvent(navKey: MovieNav) {
        viewModelScope.launch { _event.emit(HomeViewEvent.Navigate(navKey)) }
    }
}
