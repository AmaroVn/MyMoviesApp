package com.andura.designsystem.toolbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.andura.designsystem.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MovieCircleIconButtonTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun clickInvokesOnClick() {
        var clicks = 0
        rule.setContent {
            MovieAppTheme {
                MovieCircleIconButton(Icons.Default.Share, "Share", { clicks++ })
            }
        }

        rule.onNodeWithContentDescription("Share").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun buttonIs40dp() {
        rule.setContent {
            MovieAppTheme {
                MovieCircleIconButton(Icons.Default.Share, "Share", {})
            }
        }

        rule.onNodeWithContentDescription("Share")
            .assertWidthIsEqualTo(40.dp)
            .assertHeightIsEqualTo(40.dp)
    }
}
