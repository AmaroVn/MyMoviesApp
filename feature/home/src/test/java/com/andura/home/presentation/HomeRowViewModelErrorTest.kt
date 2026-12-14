package com.andura.home.presentation

import com.andura.home.domain.usecases.FetchDiscoverMoviesUseCase
import com.andura.home.domain.usecases.FetchNowPlayingMoviesUseCase
import com.andura.home.domain.usecases.FetchUpcomingMoviesUseCase
import com.andura.home.presentation.viewmodel.DiscoverMoviesViewModel
import com.andura.home.presentation.viewmodel.NowPlayingMoviesViewModel
import com.andura.home.presentation.viewmodel.UpcomingMoviesViewModel
import com.andura.models.Movie
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeRowViewModelErrorTest {
    private val fail = ResponseResult.Fail(IOException("offline"))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun upcomingViewModel_fail_endsInError() {
        val vm = UpcomingMoviesViewModel(FetchUpcomingMoviesUseCase { fail })
        vm.loadData()
        assertEquals(HomeViewState.Error, vm.viewState.value)
    }

    @Test
    fun nowPlayingViewModel_fail_endsInError() {
        val vm = NowPlayingMoviesViewModel(FetchNowPlayingMoviesUseCase { fail })
        vm.loadData()
        assertEquals(HomeViewState.Error, vm.viewState.value)
    }

    @Test
    fun discoverViewModel_fail_endsInError() {
        val vm = DiscoverMoviesViewModel(FetchDiscoverMoviesUseCase { fail })
        vm.loadData()
        assertEquals(HomeViewState.Error, vm.viewState.value)
    }

    @Test
    fun upcomingViewModel_loadDataAgain_afterFail_endsInError() {
        val vm = UpcomingMoviesViewModel(FetchUpcomingMoviesUseCase { fail })
        vm.loadData()
        vm.loadData()
        assertEquals(HomeViewState.Error, vm.viewState.value)
    }

    @Test
    fun upcomingViewModel_success_endsInContent() {
        val movies = listOf(Movie(id = 1))
        val vm = UpcomingMoviesViewModel(FetchUpcomingMoviesUseCase { ResponseResult.Success(movies) })
        vm.loadData()
        val state = vm.viewState.value
        assertEquals(movies, (state as HomeViewState.Content).upcomingMovies)
    }

    @Test
    fun upcomingViewModel_failAfterContent_keepsContent() {
        val movies = listOf(Movie(id = 1))
        var result: ResponseResult<List<Movie>> = ResponseResult.Success(movies)
        val vm = UpcomingMoviesViewModel(FetchUpcomingMoviesUseCase { result })
        vm.loadData()

        // Coming back to the home offline reloads the row; what was already shown must stay.
        result = fail
        vm.loadData()

        assertEquals(movies, (vm.viewState.value as HomeViewState.Content).upcomingMovies)
    }
}
