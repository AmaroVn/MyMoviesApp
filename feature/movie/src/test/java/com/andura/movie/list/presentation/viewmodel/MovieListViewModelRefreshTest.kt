package com.andura.movie.list.presentation.viewmodel

import androidx.paging.PagingData
import com.andura.navigation.keys.movie.FeatureName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieListViewModelRefreshTest {
    private val viewModel = MovieListViewModel { flowOf(PagingData.empty()) }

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
}
