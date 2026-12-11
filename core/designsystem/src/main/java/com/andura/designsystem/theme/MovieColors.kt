package com.andura.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MovieColors(
    val primary: Color = Color.Unspecified,
    val primaryVariant: Color = Color.Unspecified,
    val secondary: Color = Color.Unspecified,
    val surface: Color = Color.White,
    val background: Color = CardBackground,
    val text: Color = DarkText,
    val textSecondary: Color = TextPlaceholder
)

val AccentPink = Color(0xFFFF2D55)
val SoftPink = Color(0xFFFFE5EC)
val CardBackground = Color(0xFFF6F6F8)
val DarkText = Color(0xFF111111)
val Purple200 = Color(0xFFBB86FC)
val Purple500 = Color(0xFF6200EE)
val Purple700 = Color(0xFFD0CFF)
val Teal200 = Color(0xFF03DAC5)
val TextPlaceholder = Color(0xFF8E8E93)
val LightSurface = Color(0xFFFFFFFF)
val DarkSurface = Color(0xFF0E0E10)
val DarkBackground = Color(0xFF1C1C1F)
val LightText = Color(0xFFF2F2F4)

val LightColorScheme = lightColorScheme(
    primary = Purple200,
    secondary = AccentPink,
    background = LightSurface,
    surface = LightSurface,
)

val DarkColorScheme = darkColorScheme(
    primary = Purple500,
    secondary = SoftPink,
    background = DarkSurface,
    surface = DarkSurface,
)

val LightMovieColors = MovieColors(
    primary = Purple200,
    primaryVariant = Teal200,
    secondary = AccentPink,
    surface = LightSurface,
)

val DarkMovieColors = MovieColors(
    primary = Purple500,
    primaryVariant = Purple700,
    secondary = SoftPink,
    surface = DarkSurface,
    background = DarkBackground,
    text = LightText,
    textSecondary = TextPlaceholder,
)

val LocalColors = staticCompositionLocalOf { MovieColors() }




