package com.andura.movie.detail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andura.models.Movie
import com.andura.movie.detail.presentation.MovieDetailViewAction
import com.andura.movie.detail.presentation.MovieDetailViewState
import com.andura.movie.domain.usecases.ObserveIsFavoriteUseCase
import com.andura.movie.domain.usecases.ToggleFavoriteUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class MovieDetailViewModel(
    @InjectedParam private val movie: Movie,
    observeIsFavorite: ObserveIsFavoriteUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    // One toggle at a time: each reads the stored state and then writes, so fast taps must not overlap.
    private val toggleLock = Mutex()

    val viewState: StateFlow<MovieDetailViewState> = (
        movie.id?.let { id ->
            observeIsFavorite(id)
                .map { MovieDetailViewState(isFavorite = it) }
                // If the saved state can't be read, hide the heart rather than claim "not favorite".
                .catch { emit(MovieDetailViewState()) }
        } ?: flowOf(MovieDetailViewState())
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MovieDetailViewState())

    fun dispatchAction(action: MovieDetailViewAction) {
        when (action) {
            MovieDetailViewAction.FavoriteClicked -> {
                if (movie.id == null) return
                viewModelScope.launch {
                    // A failed write leaves the database as it was; the heart keeps showing what's stored.
                    try {
                        toggleLock.withLock { toggleFavorite(movie) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
