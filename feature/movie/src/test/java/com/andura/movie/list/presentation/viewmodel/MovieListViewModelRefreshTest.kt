package com.andura.movie.list.presentation.viewmodel

import androidx.paging.PagingData
import com.andura.navigation.keys.movie.FeatureName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieListViewModelRefreshTest {
    // Created after setMain, so its viewModelScope runs on the test dispatcher.
    private val viewModel by lazy { MovieListViewModel { flowOf(PagingData.empty()) } }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun pullToRefreshOnFavoritesDoesNothing() {
        // Favorites update live from the database; a refresh would never report "done".
        viewModel.refresh(FeatureName.FAVORITE_MOVIES.name)
        assertFalse(viewModel.isRefreshing.value)
    }

    @Test
    fun pullToRefreshOnTmdbListsStillRefreshes() {
        viewModel.refresh(FeatureName.UPCOMING_MOVIES.name)
        assertTrue(viewModel.isRefreshing.value)
    }

    @Test
    fun pagingQuery_isTheDebouncedQueryBeingLoaded() = runTest {
        backgroundScope.launch { viewModel.filteredMovies.collect {} }
        viewModel.loadData(FeatureName.UPCOMING_MOVIES.name)
        advanceTimeBy(301)
        runCurrent()

        viewModel.onQueryChanged("du")
        viewModel.onQueryChanged("dune")
        // Still inside the debounce window: nothing has been loaded for the typed text yet.
        advanceTimeBy(100)
        runCurrent()
        assertEquals("", viewModel.pagingQuery.value)

        advanceTimeBy(301)
        runCurrent()
        assertEquals("dune", viewModel.pagingQuery.value)
    }
}
