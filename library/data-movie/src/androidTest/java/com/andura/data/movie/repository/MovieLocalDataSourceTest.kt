package com.andura.data.movie.repository

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andura.data.movie.local.MovieDatabase
import com.andura.models.Movie
import com.andura.models.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieLocalDataSourceTest {
    private lateinit var db: MovieDatabase
    private lateinit var dataSource: MovieLocalDataSource
    private lateinit var impl: MovieLocalDataSourceImpl
    private val movie = Movie.mock()
    private val movieId = movie.id!!

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<MovieDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        dataSource = MovieLocalDataSourceImpl(db.favoriteMovieDao())
        impl = dataSource as MovieLocalDataSourceImpl
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun isFavoriteIsFalseForUnknownMovie() = runTest {
        assertFalse(dataSource.isFavorite(movieId).first())
    }

    @Test
    fun savedMovieIsFavorite() = runTest {
        dataSource.saveFavorite(movie)
        assertTrue(dataSource.isFavorite(movieId).first())
    }

    @Test
    fun removedMovieIsNotFavorite() = runTest {
        dataSource.saveFavorite(movie)
        dataSource.removeFavorite(movieId)
        assertFalse(dataSource.isFavorite(movieId).first())
    }

    @Test
    fun savedMovieKeepsEveryField() = runTest {
        dataSource.saveFavorite(movie)
        assertEquals(movie, dataSource.favorites().first().single())
    }

    @Test
    fun savingTwiceKeepsOneRow() = runTest {
        dataSource.saveFavorite(movie)
        dataSource.saveFavorite(movie)
        assertEquals(1, dataSource.favorites().first().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun movieWithoutIdIsRejected() = runTest {
        dataSource.saveFavorite(movie.copy(id = null))
    }

    private suspend fun saveAt(time: Long, movie: Movie) {
        impl.now = { time }
        dataSource.saveFavorite(movie)
    }

    private suspend fun savedTitles() = dataSource.favorites().first().map { it.title }

    @Test
    fun favoritesAreMostRecentFirst() = runTest {
        saveAt(1, Movie(id = 1, title = "A"))
        saveAt(2, Movie(id = 2, title = "B"))
        assertEquals(listOf("B", "A"), savedTitles())
    }

    @Test
    fun resavingMovesToTop() = runTest {
        saveAt(1, Movie(id = 1, title = "A"))
        saveAt(2, Movie(id = 2, title = "B"))
        saveAt(3, Movie(id = 1, title = "A"))
        assertEquals(listOf("A", "B"), savedTitles())
    }

    @Test
    fun sameSavedAtSortsByTitle() = runTest {
        saveAt(0, Movie(id = 1, title = "Beta"))
        saveAt(0, Movie(id = 2, title = "Alpha"))
        assertEquals(listOf("Alpha", "Beta"), savedTitles())
    }
}
