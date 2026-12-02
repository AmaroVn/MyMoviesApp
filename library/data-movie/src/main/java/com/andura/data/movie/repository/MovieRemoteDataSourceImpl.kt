package com.andura.data.movie.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.andura.data.movie.api.MovieAPI
import com.andura.data.movie.api.MoviePagingSource
import com.andura.data.movie.extensions.toMovieList
import com.andura.models.Movie
import com.andura.network.config.CoroutinesDispatcherProvider
import com.andura.network.config.URLByEnvironment
import com.andura.network.extension.handleResponse
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single
internal class MovieRemoteDataSourceImpl constructor(
    private val movieAPI: MovieAPI,
    private val urlProvider: URLByEnvironment,
    private val coroutinesDispatcherProvider: CoroutinesDispatcherProvider
): MovieRemoteDataSource {
    override suspend fun getNowPlayingMovies(): ResponseResult<List<Movie>> =
        withContext(coroutinesDispatcherProvider.io) {
            movieAPI.getNowPlayingMovies()
                .handleResponse {
                    it.toMovieList(
                        urlProvider.getPosterURLbyEnvironment(),
                        urlProvider.getBackdropURLbyEnvironment()
                    )
                }
        }

    override suspend fun getUpcomingMovies(): ResponseResult<List<Movie>> =
        withContext(coroutinesDispatcherProvider.io) {
            movieAPI.getUpcomingMovies()
                .handleResponse {
                    it.toMovieList(
                        urlProvider.getPosterURLbyEnvironment(),
                        urlProvider.getBackdropURLbyEnvironment()
                    )
                }
        }

    override suspend fun getPopularMovies(): ResponseResult<List<Movie>> =
        withContext(coroutinesDispatcherProvider.io) {
            movieAPI.getPopularMovies()
                .handleResponse {
                    it.toMovieList(
                        urlProvider.getPosterURLbyEnvironment(),
                        urlProvider.getBackdropURLbyEnvironment()
                    )
                }
        }

    override suspend fun getDiscoverMovies(): ResponseResult<List<Movie>> =
        withContext(coroutinesDispatcherProvider.io) {
            movieAPI.getDiscoverMovies()
                .handleResponse {
                    it.toMovieList(
                        urlProvider.getPosterURLbyEnvironment(),
                        urlProvider.getBackdropURLbyEnvironment()
                    )
                }
        }

    override suspend fun getMoviesPaginated(featureName: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,          // Items per page load
                prefetchDistance = 3,   // Triggers load when 3 items remain (matches your 3-item buffer requirement)
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MoviePagingSource(featureName, urlProvider, movieAPI) }
        ).flow
    }
}