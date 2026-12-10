package com.andura.home.domain.usecases

import com.andura.home.domain.repository.HomeRepository
import com.andura.models.Movie
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

/** The saved movies, most recently saved first; emits again on every save or removal. */
fun interface ObserveFavoriteMoviesUseCase {
    operator fun invoke(): Flow<List<Movie>>
}

@Factory
class ObserveFavoriteMoviesUseCaseImpl(
    private val repository: HomeRepository,
) : ObserveFavoriteMoviesUseCase {
    override fun invoke(): Flow<List<Movie>> = repository.observeFavorites()
}
