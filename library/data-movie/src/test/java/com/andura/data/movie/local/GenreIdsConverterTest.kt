package com.andura.data.movie.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenreIdsConverterTest {
    private val converter = GenreIdsConverter()

    @Test
    fun genreIdsBecomeCommaSeparatedText() {
        assertEquals("878,28,18", converter.fromGenreIds(listOf(878, 28, 18)))
    }

    @Test
    fun commaSeparatedTextBecomesGenreIds() {
        assertEquals(listOf(878, 28, 18), converter.toGenreIds("878,28,18"))
    }

    @Test
    fun nullStaysNull() {
        assertNull(converter.fromGenreIds(null))
        assertNull(converter.toGenreIds(null))
    }

    @Test
    fun emptyListRoundTrips() {
        assertEquals(emptyList<Int>(), converter.toGenreIds(converter.fromGenreIds(emptyList())))
    }
}
