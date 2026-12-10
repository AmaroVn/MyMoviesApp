package com.andura.data.movie.repository

import com.andura.data.movie.local.FavoriteMovieDao
import com.andura.data.movie.local.FavoriteMovieEntity
import com.andura.data.movie.local.toEntity
import com.andura.data.movie.local.toMovie
import com.andura.models.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory

@Factory
internal class MovieLocalDataSourceImpl(
    private val dao: FavoriteMovieDao,
) : MovieLocalDataSource {
    /** Clock for [saveFavorite]; replaced in tests. */
    internal var now: () -> Long = System::currentTimeMillis

    override fun isFavorite(movieId: Int): Flow<Boolean> = dao.observeIsFavorite(movieId)

    override suspend fun saveFavorite(movie: Movie) = dao.insert(movie.toEntity(savedAt = now()))

    override suspend fun removeFavorite(movieId: Int) = dao.delete(movieId)

    override fun favorites(): Flow<List<Movie>> =
        dao.observeAll().map { rows -> rows.map(FavoriteMovieEntity::toMovie) }
}
