package com.andura.movie.detail

import com.andura.models.Movie
import com.andura.models.mock
import com.andura.movie.detail.presentation.MovieDetailViewAction
import com.andura.movie.detail.presentation.viewmodel.MovieDetailViewModel
import com.andura.movie.domain.usecases.ObserveIsFavoriteUseCase
import com.andura.movie.domain.usecases.ToggleFavoriteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailViewModelTest {
    private val repository = FakeFavoriteMovieRepository()
    private val movie = Movie.mock()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(movie: Movie = this.movie) = MovieDetailViewModel(
        movie = movie,
        observeIsFavorite = ObserveIsFavoriteUseCase(repository),
        toggleFavorite = ToggleFavoriteUseCase(repository),
    )

    /** stateIn(WhileSubscribed) only runs while someone collects. */
    private fun TestScope.collect(vm: MovieDetailViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.viewState.collect {} }

    @Test
    fun stateIsUnknownBeforeLoadingThenNotFavorite() = runTest {
        val vm = viewModel()
        assertNull(vm.viewState.value.isFavorite)
        collect(vm)
        assertEquals(false, vm.viewState.value.isFavorite)
    }

    @Test
    fun savedMovieStartsFavorite() = runTest {
        repository.save(movie)
        val vm = viewModel()
        collect(vm)
        assertEquals(true, vm.viewState.value.isFavorite)
    }

    @Test
    fun favoriteClickSavesThenRemoves() = runTest {
        val vm = viewModel()
        collect(vm)
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        assertEquals(true, vm.viewState.value.isFavorite)
        assertTrue(movie.id in repository.saved.value)
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        assertEquals(false, vm.viewState.value.isFavorite)
        assertFalse(movie.id in repository.saved.value)
    }

    @Test
    fun movieWithoutIdHasNoHeartAndClickDoesNothing() = runTest {
        val vm = viewModel(movie.copy(id = null))
        collect(vm)
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        assertNull(vm.viewState.value.isFavorite)
        assertTrue(repository.saved.value.isEmpty())
    }

    @Test
    fun failedSaveKeepsStateAndDoesNotCrash() = runTest {
        repository.failWrites = true
        val vm = viewModel()
        collect(vm)
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        assertEquals(false, vm.viewState.value.isFavorite)
    }

    @Test
    fun fastDoubleTapEndsUnsaved() = runTest {
        repository.readDelayMs = 100
        val vm = viewModel()
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        vm.dispatchAction(MovieDetailViewAction.FavoriteClicked)
        advanceUntilIdle()
        assertTrue(repository.saved.value.isEmpty())
    }

    @Test
    fun readFailureHidesHeartInsteadOfShowingNotFavorite() = runTest {
        repository.failReads = true
        val vm = viewModel()
        collect(vm)
        assertNull(vm.viewState.value.isFavorite)
    }
}
