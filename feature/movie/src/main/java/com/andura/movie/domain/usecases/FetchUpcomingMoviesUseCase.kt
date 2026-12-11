package com.andura.movie.domain.usecases

import com.andura.models.Movie
import com.andura.network.model.ResponseResult

fun interface FetchUpcomingMoviesUseCase {
    suspend operator fun invoke(): ResponseResult<List<Movie>>
}
