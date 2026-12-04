package com.andura.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieColorsTest {

    @Test
    fun darkColorsUseDarkSurfaces() {
        assertEquals(Color(0xFF0E0E10), DarkMovieColors.surface)
        assertEquals(Color(0xFF1C1C1F), DarkMovieColors.background)
        assertEquals(Color(0xFFF2F2F4), DarkMovieColors.text)
        assertEquals(Color(0xFF8E8E93), DarkMovieColors.textSecondary)
    }

    @Test
    fun lightColorsKeepCurrentValues() {
        assertEquals(Color(0xFFFFFFFF), LightMovieColors.surface)
        assertEquals(Color(0xFFF6F6F8), LightMovieColors.background)
        assertEquals(Color(0xFF111111), LightMovieColors.text)
    }

    @Test
    fun materialSchemesMatchMovieSurfaces() {
        assertEquals(LightMovieColors.surface, LightColorScheme.background)
        assertEquals(DarkMovieColors.surface, DarkColorScheme.background)
        assertEquals(DarkMovieColors.surface, DarkColorScheme.surface)
    }
}
