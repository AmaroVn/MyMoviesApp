package com.andura.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun MovieAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) DarkMovieColors else LightMovieColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalDimens provides MovieDimens(),
        LocalColors provides customColors,
        LocalTypography provides MovieTypography()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MovieAppTypography,
            content = content
        )
    }
}



object MovieAppTheme {
    val colors: MovieColors
        @Composable
        get() = LocalColors.current

    val dimens: MovieDimens
        @Composable
        get() = LocalDimens.current

    val typography: MovieTypography
        @Composable
        get() = LocalTypography.current
}
