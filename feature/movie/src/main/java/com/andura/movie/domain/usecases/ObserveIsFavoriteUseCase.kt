package com.andura.movie.domain.usecases

import com.andura.movie.domain.repository.FavoriteMovieRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveIsFavoriteUseCase(
    private val repository: FavoriteMovieRepository,
) {
    operator fun invoke(movieId: Int): Flow<Boolean> = repository.isFavorite(movieId)
}
