package com.andura.movie.domain.repository

import com.andura.models.Movie
import kotlinx.coroutines.flow.Flow

interface FavoriteMovieRepository {
    fun isFavorite(movieId: Int): Flow<Boolean>
    suspend fun save(movie: Movie)
    suspend fun remove(movieId: Int)
}
