package com.andura.movie.data

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import com.andura.data.movie.repository.MovieLocalDataSource
import com.andura.data.movie.repository.MovieRemoteDataSource
import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import com.andura.navigation.keys.movie.FeatureName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory

@Factory
class HomeRepositoryImpl constructor(
    private val remoteDataSource: MovieRemoteDataSource,
    private val localDataSource: MovieLocalDataSource,
): MovieRepository {
    override suspend fun fetchUpcomingMovies() =
        remoteDataSource.getUpcomingMovies()

    override suspend fun fetchBestMovies() =
        remoteDataSource.getPopularMovies()

    override suspend fun fetchNowPlayingMovies() =
        remoteDataSource.getNowPlayingMovies()

    override suspend fun fetchDiscoverMovies() =
        remoteDataSource.getDiscoverMovies()

    override suspend fun getMoviesPaginated(featureName: String): Flow<PagingData<Movie>> {
        // Favorites live in the local database: the whole (small) list is one page, re-emitted on every change.
        // The load states must be explicit: without them the list keeps showing its refresh spinner
        // after a re-emission (e.g. when the last favorite is removed).
        if (featureName == FeatureName.FAVORITE_MOVIES.name) {
            return localDataSource.favorites().map { PagingData.from(it, sourceLoadStates = COMPLETE) }
        }
        return remoteDataSource.getMoviesPaginated(featureName)
    }
}

/** Nothing loading and nothing more to load: the whole favorites list is already there. */
private val COMPLETE = LoadStates(
    refresh = LoadState.NotLoading(endOfPaginationReached = true),
    prepend = LoadState.NotLoading(endOfPaginationReached = true),
    append = LoadState.NotLoading(endOfPaginationReached = true),
)
