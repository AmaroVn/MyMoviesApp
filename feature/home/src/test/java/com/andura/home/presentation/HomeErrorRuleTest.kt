package com.andura.home.presentation

import com.andura.models.Movie
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeErrorRuleTest {
    private val e = HomeViewState.Error
    private val l = HomeViewState.Loading
    private val c = HomeViewState.Content()
    private val fav = listOf(Movie(id = 1))

    @Test
    fun allFailed_noFavorites_true() {
        assertTrue(shouldShowHomeError(e, e, e, emptyList()))
    }

    @Test
    fun allFailed_withFavorites_false() {
        assertFalse(shouldShowHomeError(e, e, e, fav))
    }

    @Test
    fun oneRowFailed_false() {
        assertFalse(shouldShowHomeError(c, e, c, emptyList()))
    }

    @Test
    fun stillLoading_false() {
        assertFalse(shouldShowHomeError(e, e, l, emptyList()))
    }

    @Test
    fun favoritesNotLoadedYet_false() {
        // Offline, rows can fail before the saved favorites are read; don't flash the error.
        assertFalse(shouldShowHomeError(e, e, e, favorites = null))
    }
}
