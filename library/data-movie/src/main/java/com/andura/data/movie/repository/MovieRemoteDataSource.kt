package com.andura.data.movie.repository

import androidx.paging.PagingData
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.flow.Flow

interface MovieRemoteDataSource {
    suspend fun getNowPlayingMovies(): ResponseResult<List<Movie>>

    suspend fun getUpcomingMovies(): ResponseResult<List<Movie>>

    suspend fun getPopularMovies(): ResponseResult<List<Movie>>

    suspend fun getDiscoverMovies(): ResponseResult<List<Movie>>

    suspend fun getMoviesPaginated(featureName: String): Flow<PagingData<Movie>>
}
