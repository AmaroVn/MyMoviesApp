package com.andura.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsLocalDataSourceImplTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun TestScope.source(): SettingsLocalDataSource =
        SettingsLocalDataSourceImpl(
            PreferenceDataStoreFactory.create(
                scope = backgroundScope,
                produceFile = { File(tmp.root, "settings.preferences_pb") }
            )
        )

    @Test
    fun isNullWhenNothingSaved() = runTest {
        assertNull(source().darkMode.first())
    }

    @Test
    fun savesTrueAndFalse() = runTest {
        val source = source()
        source.setDarkMode(true)
        assertEquals(true, source.darkMode.first())
        source.setDarkMode(false)
        assertEquals(false, source.darkMode.first())
    }

    @Test
    fun lastWriteWins() = runTest {
        val source = source()
        source.setDarkMode(true)
        source.setDarkMode(false)
        source.setDarkMode(true)
        assertEquals(true, source.darkMode.first())
    }
}
