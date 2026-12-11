package com.andura.home.domain.repository

import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    suspend fun fetchUpcomingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchBestMovies(): ResponseResult<List<Movie>>
    suspend fun fetchNowPlayingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchDiscoverMovies(): ResponseResult<List<Movie>>
    fun observeFavorites(): Flow<List<Movie>>
}
