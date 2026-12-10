package com.andura.movie.domain.usecases

import com.andura.models.Movie
import com.andura.movie.domain.repository.FavoriteMovieRepository
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

/**
 * Saves the movie if it isn't a favorite yet, removes it otherwise.
 * Decides from what is stored, not from the screen, so fast double taps stay consistent.
 */
@Factory
class ToggleFavoriteUseCase(
    private val repository: FavoriteMovieRepository,
) {
    suspend operator fun invoke(movie: Movie) {
        val movieId = requireNotNull(movie.id) { "A movie without an id can't be a favorite" }
        if (repository.isFavorite(movieId).first()) repository.remove(movieId) else repository.save(movie)
    }
}
