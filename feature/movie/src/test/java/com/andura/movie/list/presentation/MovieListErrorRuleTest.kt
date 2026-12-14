package com.andura.movie.list.presentation

import androidx.paging.LoadState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MovieListErrorRuleTest {
    private val error = LoadState.Error(IOException("offline"))

    @Test
    fun refreshError_noItems_true() {
        assertTrue(isInitialLoadError(error, itemCount = 0, searchQuery = "", loadedQuery = ""))
    }

    @Test
    fun refreshError_withItems_false() {
        assertFalse(isInitialLoadError(error, itemCount = 3, searchQuery = "", loadedQuery = ""))
    }

    @Test
    fun refreshLoading_noItems_false() {
        assertFalse(isInitialLoadError(LoadState.Loading, itemCount = 0, searchQuery = "", loadedQuery = ""))
    }

    @Test
    fun notLoading_noItems_false() {
        assertFalse(isInitialLoadError(
                LoadState.NotLoading(endOfPaginationReached = false),
                itemCount = 0,
                searchQuery = "",
                loadedQuery = ""
            )
        )
    }

    @Test
    fun newSearchFails_whileOldResultsShown_true() {
        // Paging keeps the previous query's items on screen while the new search loads.
        assertTrue(isInitialLoadError(error, itemCount = 5, searchQuery = "dune", loadedQuery = ""))
    }

    @Test
    fun refreshFails_forSameQuery_keepsItems_false() {
        assertFalse(isInitialLoadError(error, itemCount = 5, searchQuery = "dune", loadedQuery = "dune"))
    }
}
