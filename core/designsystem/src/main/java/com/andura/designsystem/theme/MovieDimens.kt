package com.andura.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val LETTER_SPACING_TIGHT = -0.01f

@Immutable
data class MovieDimens(
    // Edge Radius
    val borderRadiusNone: Dp = 0.dp,
    val borderRadiusSm: Dp = 8.dp,
    val borderRadiusMd: Dp = 16.dp,
    val borderRadiusLg: Dp = 24.dp,
    val borderRadiusXlg: Dp = 28.dp,

    // Full Radius
    val borderRadiusRound: Dp = 400.dp,

    // Spacing
    val spacing2: Dp = 2.dp,
    val spacing4: Dp = 4.dp,
    val spacing8: Dp = 8.dp,
    val spacing16: Dp = 16.dp,

    // Font Size
    val fontSizeXs: TextUnit = 12.sp,
    val fontSizeS: TextUnit = 14.sp,
    val fontSizeM: TextUnit = 16.sp,
    val fontSizeL: TextUnit = 20.sp,
    val fontSizeXl: TextUnit = 24.sp,
    val fontSizeXxl: TextUnit = 32.sp,

    // LineHeight
    val lineHeightXs: TextUnit = 16.sp,
    val lineHeightS: TextUnit = 20.sp,
    val lineHeightM: TextUnit = 24.sp,
    val lineHeightL: TextUnit = 28.sp,
    val lineHeightXl: TextUnit = 40.sp,

    // LetterSpacing
    val letterSpacingS: TextUnit = LETTER_SPACING_TIGHT.sp,
    val letterSpacingM: TextUnit = 0.00.sp,
    val letterSpacingL: TextUnit = 0.02.sp,
)

val LocalDimens = staticCompositionLocalOf { MovieDimens() }
