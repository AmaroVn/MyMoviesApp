package com.andura.movie.data

import com.andura.data.movie.repository.MovieLocalDataSource
import com.andura.models.Movie
import com.andura.movie.domain.repository.FavoriteMovieRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class FavoriteMovieRepositoryImpl(
    private val localDataSource: MovieLocalDataSource,
) : FavoriteMovieRepository {
    override fun isFavorite(movieId: Int): Flow<Boolean> = localDataSource.isFavorite(movieId)

    override suspend fun save(movie: Movie) = localDataSource.saveFavorite(movie)

    override suspend fun remove(movieId: Int) = localDataSource.removeFavorite(movieId)
}
