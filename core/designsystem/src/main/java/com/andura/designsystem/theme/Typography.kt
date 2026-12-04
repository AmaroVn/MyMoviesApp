package com.andura.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.andura.designsystem.R

val Suse: FontFamily = FontFamily(
    Font(R.font.suse_thin, FontWeight.Thin),
    Font(R.font.suse_bold, FontWeight.Bold),
    Font(R.font.suse_semibold, FontWeight.SemiBold),
    Font(R.font.suse_extrabold, FontWeight.ExtraBold),
    Font(R.font.suse_light, FontWeight.Light),
    Font(R.font.suse_regular, FontWeight.Normal),
    Font(R.font.suse_medium, FontWeight.Medium)
)

@Immutable
data class MovieTypography(
    val title01Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontWeight = FontWeight.Bold,
        fontSize = MovieDimens().fontSizeL,
        lineHeight = MovieDimens().lineHeightL
    ),
    val label01Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontWeight = FontWeight.Bold,
        fontSize = MovieDimens().fontSizeL,
        lineHeight = MovieDimens().lineHeightXs
    ),
    val label02Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontSize = MovieDimens().fontSizeXs,
        lineHeight = MovieDimens().lineHeightXs
    ),
    val label03Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontWeight = FontWeight.Medium,
        fontSize = MovieDimens().fontSizeM,
        lineHeight = MovieDimens().lineHeightM,
        letterSpacing = MovieDimens().letterSpacingL
    ),
    val bodyText01Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontWeight = FontWeight.Medium,
        fontSize = MovieDimens().fontSizeL,
        lineHeight = MovieDimens().lineHeightS,
        letterSpacing = MovieDimens().letterSpacingS
    ),
    val bodyText02Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontSize = MovieDimens().fontSizeM,
        lineHeight = MovieDimens().lineHeightS,
        letterSpacing = MovieDimens().letterSpacingS
    ),
    val bodyText03Style: TextStyle = TextStyle(
        fontFamily = Suse,
        fontWeight = FontWeight.Medium,
        fontSize = MovieDimens().fontSizeM,
        lineHeight = MovieDimens().lineHeightM,
        letterSpacing = MovieDimens().letterSpacingM
    )
)

private val movieTypography = MovieTypography()
val MovieAppTypography = Typography(
    bodyLarge = movieTypography.bodyText01Style,
    bodyMedium = movieTypography.bodyText02Style,
    bodySmall = movieTypography.bodyText03Style,
    labelLarge = movieTypography.label01Style,
    labelMedium = movieTypography.label02Style,
    labelSmall = movieTypography.label03Style,
)

val LocalTypography = staticCompositionLocalOf { MovieTypography() }
