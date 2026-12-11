package com.andura.movie.domain.repository

import androidx.paging.PagingData
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun fetchUpcomingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchBestMovies(): ResponseResult<List<Movie>>
    suspend fun fetchNowPlayingMovies(): ResponseResult<List<Movie>>
    suspend fun fetchDiscoverMovies(): ResponseResult<List<Movie>>
    suspend fun getMoviesPaginated(featureName: String): Flow<PagingData<Movie>>
}
