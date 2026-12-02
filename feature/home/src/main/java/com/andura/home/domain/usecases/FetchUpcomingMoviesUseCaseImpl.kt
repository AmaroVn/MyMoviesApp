package com.andura.home.domain.usecases

import com.andura.home.domain.repository.HomeRepository
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

@Factory
class FetchUpcomingMoviesUseCaseImpl constructor(
    private val repository: HomeRepository
): FetchUpcomingMoviesUseCase {
    override suspend fun invoke(): ResponseResult<List<Movie>> {
        return repository.fetchUpcomingMovies()
    }
}