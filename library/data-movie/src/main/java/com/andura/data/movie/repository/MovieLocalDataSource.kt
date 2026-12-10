package com.andura.data.movie.repository

import com.andura.models.Movie
import kotlinx.coroutines.flow.Flow

/** Movies stored on the device. Today: the user's favorites. */
interface MovieLocalDataSource {
    /** Emits whether the movie is saved, and again every time that changes. */
    fun isFavorite(movieId: Int): Flow<Boolean>

    /** Saves the whole movie. Throws [IllegalArgumentException] if [Movie.id] is null. */
    suspend fun saveFavorite(movie: Movie)

    suspend fun removeFavorite(movieId: Int)

    /** Every saved movie, for the future favorites list. */
    fun favorites(): Flow<List<Movie>>
}
