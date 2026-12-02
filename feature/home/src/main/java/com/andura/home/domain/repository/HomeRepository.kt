package com.andura.home.domain.repository

import com.andura.models.Movie
import com.andura.network.model.ResponseResult

interface HomeRepository {
    suspend fun fetchUpcomingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchBestMovies(): ResponseResult<List<Movie>>
    suspend fun fetchNowPlayingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchDiscoverMovies(): ResponseResult<List<Movie>>
}