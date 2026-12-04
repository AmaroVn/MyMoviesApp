package com.andura.designsystem.adaptive

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True when a screen is shown as the detail pane of a list-detail split rather than full screen.
 * Screens use it to drop full-screen-only behavior, such as forcing the status bar icon color.
 */
val LocalInDetailPane: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }
