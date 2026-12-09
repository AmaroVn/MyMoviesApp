package com.andura.data.settings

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

    private val file get() = File(tmp.root, "settings.preferences_pb")

    private fun TestScope.source(): SettingsLocalDataSource =
        SettingsLocalDataSourceImpl(createSettingsDataStore(backgroundScope) { file })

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

    @Test
    fun corruptFileFallsBackToFollowingTheSystem() = runTest {
        file.writeBytes(byteArrayOf(0x7f, 0x00, 0x13, 0x37, 0x42))

        assertNull(source().darkMode.first())
    }

    @Test
    fun corruptFileCanBeOverwrittenWithANewChoice() = runTest {
        file.writeBytes(byteArrayOf(0x7f, 0x00, 0x13, 0x37, 0x42))
        val source = source()

        source.setDarkMode(true)

        assertEquals(true, source.darkMode.first())
    }
}
