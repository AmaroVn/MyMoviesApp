package com.andura.movie.domain.usecases

import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

@Factory
class FetchUpcomingMoviesUseCaseImpl constructor(
    private val repository: MovieRepository
): FetchUpcomingMoviesUseCase {
    override suspend fun invoke(): ResponseResult<List<Movie>> {
        return repository.fetchUpcomingMovies()
    }
}