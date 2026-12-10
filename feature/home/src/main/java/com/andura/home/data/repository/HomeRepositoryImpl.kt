package com.andura.home.data.repository

import com.andura.data.movie.repository.MovieLocalDataSource
import com.andura.data.movie.repository.MovieRemoteDataSource
import com.andura.home.domain.repository.HomeRepository
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import org.koin.core.annotation.Factory

@Factory
class HomeRepositoryImpl constructor(
    private val remoteDataSource: MovieRemoteDataSource,
    private val localDataSource: MovieLocalDataSource,
): HomeRepository {
    override suspend fun fetchUpcomingMovies() =
        remoteDataSource.getUpcomingMovies()

    override suspend fun fetchBestMovies() =
        remoteDataSource.getPopularMovies()

    override suspend fun fetchNowPlayingMovies() =
        remoteDataSource.getNowPlayingMovies()

    override suspend fun fetchDiscoverMovies() =
        remoteDataSource.getDiscoverMovies()

    override fun observeFavorites() = localDataSource.favorites()
}