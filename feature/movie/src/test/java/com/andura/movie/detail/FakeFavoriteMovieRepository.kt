package com.andura.movie.detail

import com.andura.models.Movie
import com.andura.movie.domain.repository.FavoriteMovieRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeFavoriteMovieRepository : FavoriteMovieRepository {
    val saved = MutableStateFlow<Map<Int, Movie>>(emptyMap())
    var failWrites = false
    var failReads = false
    /** Simulates a slow database read, so concurrent toggles can overlap. */
    var readDelayMs = 0L

    override fun isFavorite(movieId: Int): Flow<Boolean> = saved.map {
        if (failReads) throw IllegalStateException("database unavailable")
        if (readDelayMs > 0) delay(readDelayMs)
        movieId in it
    }

    override suspend fun save(movie: Movie) {
        if (failWrites) throw IllegalStateException("disk full")
        saved.value = saved.value + (movie.id!! to movie)
    }

    override suspend fun remove(movieId: Int) {
        if (failWrites) throw IllegalStateException("disk full")
        saved.value = saved.value - movieId
    }
}
