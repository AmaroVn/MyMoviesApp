package com.andura.home.domain.usecases

import com.andura.home.domain.repository.HomeRepository
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

fun interface FetchNowPlayingMoviesUseCase {
    suspend operator fun invoke(): ResponseResult<List<Movie>>
}

@Factory
class FetchNowPlayingMoviesUseCaseImpl constructor(
    private val repository: HomeRepository
): FetchNowPlayingMoviesUseCase {
    override suspend fun invoke(): ResponseResult<List<Movie>> {
        return repository.fetchNowPlayingMovies()
    }
}