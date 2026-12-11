package com.andura.mymoviesapp.presentation.adaptive

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import com.andura.navigation.keys.home.HomeNav
import com.andura.models.Movie
import com.andura.navigation.keys.movie.MovieNav
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class ListDetailPanesTest {

    private val home = NavEntry<Any>("home") {}
    private val list = NavEntry<Any>("list", metadata = listPane()) {}
    private val detail = NavEntry<Any>("detail", metadata = detailPane()) {}

    private val listKey = MovieNav.MovieList("BEST_MOVIES")
    private fun movie(title: String) =
        MovieNav.MovieDetail(title, "", "", "", "", "", Movie(id = title.hashCode(), title = title))
    private val d1 = movie("Dune")
    private val d2 = movie("Alien")

    @Test
    fun listOnTopWhenWideShowsListWithPlaceholder() {
        val panes = selectListDetailPanes(listOf(home, list), isWide = true)!!
        assertSame(list, panes.list)
        assertNull(panes.detail)
    }

    @Test
    fun detailOverListWhenWideShowsBoth() {
        val panes = selectListDetailPanes(listOf(home, list, detail), isWide = true)!!
        assertSame(list, panes.list)
        assertSame(detail, panes.detail)
    }

    @Test
    fun detailOverHomeIsNotSplit() {
        assertNull(selectListDetailPanes(listOf(home, detail), isWide = true))
    }

    @Test
    fun detailNotDirectlyOverListIsNotSplit() {
        assertNull(selectListDetailPanes(listOf(list, home, detail), isWide = true))
    }

    @Test
    fun narrowWindowIsNeverSplit() {
        assertNull(selectListDetailPanes(listOf(home, list, detail), isWide = false))
        assertNull(selectListDetailPanes(listOf(home, list), isWide = false))
    }

    @Test
    fun opensDetailOnTopOfList() {
        val stack = mutableListOf<NavKey>(HomeNav.Home, listKey)
        stack.openMovieDetail(d1)
        assertEquals(listOf(HomeNav.Home, listKey, d1), stack)
    }

    @Test
    fun replacesDetailDirectlyOverList() {
        val stack = mutableListOf<NavKey>(HomeNav.Home, listKey, d1)
        stack.openMovieDetail(d2)
        assertEquals(listOf(HomeNav.Home, listKey, d2), stack)
    }

    @Test
    fun replacesDetailWhenSameMovieTappedTwice() {
        val stack = mutableListOf<NavKey>(HomeNav.Home, listKey, d1)
        stack.openMovieDetail(d1)
        assertEquals(listOf(HomeNav.Home, listKey, d1), stack)
    }

    @Test
    fun doesNotReplaceDetailNotOverList() {
        val stack = mutableListOf<NavKey>(HomeNav.Home, d1)
        stack.openMovieDetail(d2)
        assertEquals(listOf(HomeNav.Home, d1, d2), stack)
    }
}
