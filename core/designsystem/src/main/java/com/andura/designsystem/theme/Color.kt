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

val LightColorScheme = lightColorScheme(
    primary = Purple200,
    secondary = AccentPink,
)

val DarkColorScheme = darkColorScheme(
    primary = Purple500,
    secondary = SoftPink
)

val LightMovieColors = MovieColors(
    primary = Purple200,
    primaryVariant = Teal200,
    secondary = AccentPink,
)

val DarkMovieColors = MovieColors(
    primary = Purple500,
    primaryVariant = Purple700,
    secondary = SoftPink,
)

val LocalColors = staticCompositionLocalOf { MovieColors() }




