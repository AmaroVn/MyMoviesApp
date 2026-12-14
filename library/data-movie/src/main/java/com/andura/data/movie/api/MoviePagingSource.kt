package com.andura.data.movie.api

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.andura.data.movie.extensions.toMovieList
import com.andura.models.Movie
import com.andura.navigation.keys.movie.FeatureName
import com.andura.network.config.URLByEnvironment
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

internal class MoviePagingSource(
    private val featureName: String,
    private val urlProvider: URLByEnvironment,
    private val movieAPI: MovieAPI
): PagingSource<Int, Movie>() {
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: 1

        return try {
            val response = getAPI(movieAPI = movieAPI, featureName = featureName, page = page)

            if (response.isSuccessful) {
                val body = response.body()

                if (body != null) {
                    val movies = body.toMovieList(
                        urlProvider.getPosterURLbyEnvironment(),
                        urlProvider.getBackdropURLbyEnvironment()
                    )
                    val totalPages = body.totalPages ?: 1

                    LoadResult.Page(
                        data = movies,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (movies.isEmpty() || page >= totalPages) null else page + 1
                    )
                } else {
                    // Response body was null despite successful HTTP status
                    LoadResult.Error(NullPointerException("Response body was null"))
                }
            } else {
                // Non-2xx HTTP error code (404, 500, etc.)
                LoadResult.Error(HttpException(response))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

private suspend fun getAPI(featureName: String, movieAPI: MovieAPI, page: Int) =
    when(featureName) {
        FeatureName.BEST_MOVIES.name -> {
            movieAPI.getPopularMovies(page = page)
        }
        FeatureName.UPCOMING_MOVIES.name -> {
            movieAPI.getUpcomingMovies(page = page)
        }
        FeatureName.DISCOVER_MOVIES.name -> {
            movieAPI.getDiscoverMovies(page = page)
        }
        FeatureName.NOW_PLAYING_MOVIES.name -> {
            movieAPI.getNowPlayingMovies(page = page)
        }
        else -> {
            movieAPI.getPopularMovies(page = page)
        }
    }
