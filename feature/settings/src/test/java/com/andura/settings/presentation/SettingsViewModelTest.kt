package com.andura.settings.presentation

import com.andura.settings.domain.repository.SettingsRepository
import com.andura.settings.domain.usecases.ObserveDarkModeUseCase
import com.andura.settings.domain.usecases.SetDarkModeUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private class FakeSettingsRepository : SettingsRepository {
        override val darkMode = MutableStateFlow<Boolean?>(null)
        var failWrites = false
        override suspend fun setDarkMode(enabled: Boolean) {
            if (failWrites) throw IOException("disk full")
            darkMode.value = enabled
        }
    }

    private val repository = FakeSettingsRepository()
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = SettingsViewModel(ObserveDarkModeUseCase(repository), SetDarkModeUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun isNotLoadedBeforeTheFirstRead() {
        assertFalse(viewModel.viewState.value.isLoaded)
    }

    @Test
    fun startsWithNothingSaved() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.viewState.collect {} }

        assertTrue(viewModel.viewState.value.isLoaded)
        assertNull(viewModel.viewState.value.darkMode)
    }

    @Test
    fun failedSaveKeepsPreviousChoice() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.viewState.collect {} }
        repository.failWrites = true

        viewModel.dispatchAction(SettingsViewAction.DarkModeToggled(true))

        assertNull(viewModel.viewState.value.darkMode)
    }

    @Test
    fun reflectsSavedChoice() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.viewState.collect {} }

        repository.darkMode.value = true

        assertEquals(true, viewModel.viewState.value.darkMode)
    }

    @Test
    fun toggleSavesChoice() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.viewState.collect {} }

        viewModel.dispatchAction(SettingsViewAction.DarkModeToggled(false))

        assertEquals(false, repository.darkMode.value)
        assertEquals(false, viewModel.viewState.value.darkMode)
    }
}
