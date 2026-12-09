package com.andura.mymoviesapp.presentation.theme

import com.andura.data.settings.SettingsLocalDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppThemeViewModelTest {

    /** Emits only when told to, so the test can observe the state before the first read. */
    private class FakeSettingsLocalDataSource : SettingsLocalDataSource {
        val values = MutableSharedFlow<Boolean?>(replay = 1)
        override val darkMode: Flow<Boolean?> = values
        override suspend fun setDarkMode(enabled: Boolean) {
            values.emit(enabled)
        }
    }

    private val dataSource = FakeSettingsLocalDataSource()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startsLoadingThenReady() = runTest {
        val viewModel = AppThemeViewModel(dataSource)
        assertEquals(AppThemeState.Loading, viewModel.state.value)

        dataSource.values.emit(null)

        assertEquals(AppThemeState.Ready(darkMode = null), viewModel.state.value)
    }

    @Test
    fun readyCarriesSavedChoice() = runTest {
        val viewModel = AppThemeViewModel(dataSource)

        dataSource.values.emit(true)

        assertEquals(AppThemeState.Ready(darkMode = true), viewModel.state.value)
    }
}
