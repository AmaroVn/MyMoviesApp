package com.andura.home.presentation

import com.andura.home.domain.usecases.ObserveFavoriteMoviesUseCase
import com.andura.home.presentation.viewmodel.FavoriteMoviesViewModel
import com.andura.models.Movie
import com.andura.navigation.keys.movie.FeatureName
import com.andura.navigation.keys.movie.MovieNav
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteMoviesViewModelTest {
    private val saved = MutableStateFlow<List<Movie>>(emptyList())
    private val a = Movie(id = 1, title = "A", voteAverage = 7.0)
    private val b = Movie(id = 2, title = "B", voteAverage = 8.0)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(source: Flow<List<Movie>> = saved) =
        FavoriteMoviesViewModel(ObserveFavoriteMoviesUseCase { source })

    private fun TestScope.collect(vm: FavoriteMoviesViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.viewState.collect {} }

    @Test
    fun emptyUntilSomethingSaved() = runTest {
        val vm = viewModel()
        collect(vm)
        assertTrue(vm.viewState.value!!.isEmpty())
    }

    @Test
    fun showsMoviesInRepositoryOrder() = runTest {
        saved.value = listOf(b, a)
        val vm = viewModel()
        collect(vm)
        assertEquals(listOf(b, a), vm.viewState.value)
    }

    @Test
    fun updatesLiveWhenRemoved() = runTest {
        saved.value = listOf(b, a)
        val vm = viewModel()
        collect(vm)
        saved.value = emptyList()
        assertTrue(vm.viewState.value!!.isEmpty())
    }

    @Test
    fun seeAllNavigatesToFavoritesList() = runTest {
        val vm = viewModel()
        val event = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            assertEquals(
                HomeViewEvent.Navigate(MovieNav.MovieList(FeatureName.FAVORITE_MOVIES.name)),
                vm.event.first()
            )
        }
        vm.dispatchAction(HomeViewAction.SeeAllMoviesClicked)
        assertTrue(event.isCompleted)
    }

    @Test
    fun movieClickNavigatesToItsDetail() = runTest {
        val vm = viewModel()
        var navKey: Any? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            navKey = (vm.event.first() as HomeViewEvent.Navigate).navKey
        }
        vm.dispatchAction(HomeViewAction.MovieClicked(a))
        assertEquals(a, (navKey as MovieNav.MovieDetail).movie)
    }

    @Test
    fun readErrorShowsNoRow() = runTest {
        val vm = viewModel(flow { throw IllegalStateException("database unavailable") })
        collect(vm)
        assertTrue(vm.viewState.value!!.isEmpty())
    }
}
