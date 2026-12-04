package com.andura.mymoviesapp.presentation.adaptive

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategyScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListDetailSceneStrategyTest {

    private val home = NavEntry<Any>("home") {}
    private val list = NavEntry<Any>("list", metadata = listPane()) {}
    private val detail = NavEntry<Any>("detail", metadata = detailPane()) {}
    private val otherDetail = NavEntry<Any>("other", metadata = detailPane()) {}

    private fun scene(entries: List<NavEntry<Any>>, isWide: Boolean = true): Scene<Any>? =
        with(ListDetailSceneStrategy<Any>(isWide) {}) {
            SceneStrategyScope<Any>().calculateScene(entries)
        }

    @Test
    fun splitSceneIsKeyedOnTheListAndPopsOneEntry() {
        val split = scene(listOf(home, list, detail))!!
        assertEquals(list.contentKey, split.key)
        assertEquals(listOf(home, list), split.previousEntries)
        assertEquals(listOf(list, detail), split.entries)

        val placeholder = scene(listOf(home, list))!!
        assertEquals(list.contentKey, placeholder.key)
        assertEquals(listOf(home), placeholder.previousEntries)
    }

    @Test
    fun narrowWindowGivesNoScene() {
        assertNull(scene(listOf(home, list, detail), isWide = false))
    }

    @Test
    fun scenesWithTheSameEntriesAreEqual() {
        assertEquals(scene(listOf(home, list, detail)), scene(listOf(home, list, detail)))
        assertEquals(scene(listOf(home, list, detail)).hashCode(), scene(listOf(home, list, detail)).hashCode())
        assertNotEquals(scene(listOf(home, list, detail)), scene(listOf(home, list, otherDetail)))
    }
}
