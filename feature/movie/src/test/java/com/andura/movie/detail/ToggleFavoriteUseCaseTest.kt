package com.andura.movie.detail

import com.andura.models.Movie
import com.andura.models.mock
import com.andura.movie.domain.usecases.ToggleFavoriteUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToggleFavoriteUseCaseTest {
    private val repository = FakeFavoriteMovieRepository()
    private val toggle = ToggleFavoriteUseCase(repository)
    private val movie = Movie.mock()

    @Test
    fun toggleSavesWhenNotSaved() = runTest {
        toggle(movie)
        assertEquals(movie, repository.saved.value[movie.id])
    }

    @Test
    fun toggleRemovesWhenAlreadySaved() = runTest {
        repository.save(movie)
        toggle(movie)
        assertTrue(repository.saved.value.isEmpty())
    }

    @Test
    fun twoTogglesLeaveItUnsaved() = runTest {
        toggle(movie)
        toggle(movie)
        assertTrue(repository.saved.value.isEmpty())
    }
}
