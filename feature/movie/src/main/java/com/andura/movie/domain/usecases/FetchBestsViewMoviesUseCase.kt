package com.andura.movie.domain.usecases

import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

fun interface FetchBestsViewMoviesUseCase {
    suspend operator fun invoke(): ResponseResult<List<Movie>>
}

@Factory
class FetchBestsViewMoviesUseCaseImpl constructor(
    private val repository: MovieRepository
): FetchBestsViewMoviesUseCase {
    override suspend fun invoke(): ResponseResult<List<Movie>> {
        return repository.fetchBestMovies()
    }
}