package com.andura.movie.domain.usecases

import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

fun interface FetchNowPlayingMoviesUseCase {
    suspend operator fun invoke(): ResponseResult<List<Movie>>
}

@Factory
class FetchNowPlayingMoviesUseCaseImpl constructor(
    private val repository: MovieRepository
): FetchNowPlayingMoviesUseCase {
    override suspend fun invoke(): ResponseResult<List<Movie>> {
        return repository.fetchNowPlayingMovies()
    }
}