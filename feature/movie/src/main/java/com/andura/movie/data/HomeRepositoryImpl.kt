package com.andura.movie.data

import androidx.paging.PagingData
import com.andura.data.movie.repository.MovieRemoteDataSource
import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class HomeRepositoryImpl constructor(
    private val remoteDataSource: MovieRemoteDataSource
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
        return remoteDataSource.getMoviesPaginated(featureName)
    }
}