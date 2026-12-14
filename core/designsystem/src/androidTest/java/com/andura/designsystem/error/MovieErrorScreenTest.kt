package com.andura.designsystem.error

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.ToolbarAction
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovieErrorScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val defaultTitle = "Something went wrong"
    private val defaultSubtitle =
        "We couldn't load this right now. Check your connection and try again."

    private fun setScreen(content: @Composable () -> Unit) {
        rule.setContent { MovieAppTheme { content() } }
    }

    @Test
    fun defaults_showDefaultTitleAndSubtitleAndIcon() {
        setScreen { MovieErrorScreen() }

        rule.onNodeWithText(defaultTitle).assertIsDisplayed()
        rule.onNodeWithText(defaultSubtitle).assertIsDisplayed()
        rule.onNodeWithTag(MOVIE_ERROR_ICON_TEST_TAG).assertIsDisplayed()
    }

    @Test
    fun customTexts_areShown() {
        setScreen {
            MovieErrorScreen(title = "No movies", subtitle = "Try later", toolbarTitle = "Upcoming")
        }

        rule.onNodeWithText("No movies").assertIsDisplayed()
        rule.onNodeWithText("Try later").assertIsDisplayed()
        rule.onNodeWithText("Upcoming").assertIsDisplayed()
        rule.onNodeWithText(defaultTitle).assertDoesNotExist()
    }

    @Test
    fun nullIcon_showsNoIcon() {
        setScreen { MovieErrorScreen(icon = null) }

        rule.onNodeWithTag(MOVIE_ERROR_ICON_TEST_TAG).assertDoesNotExist()
        rule.onNodeWithText(defaultTitle).assertIsDisplayed()
    }

    @Test
    fun noCallbacks_showsNoButtons() {
        setScreen { MovieErrorScreen() }

        rule.onNodeWithText("Try again").assertDoesNotExist()
        rule.onNodeWithText("OK").assertDoesNotExist()
        rule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun retryButton_showsAndClicks_whenOnRetryClickSet() {
        var retries = 0
        setScreen { MovieErrorScreen(onRetryClick = { retries++ }) }

        rule.onNodeWithText("Try again").performClick()

        assertEquals(1, retries)
        rule.onNodeWithText("OK").assertDoesNotExist()
    }

    @Test
    fun okButton_showsAndClicks_whenOnOkClickSet() {
        var oks = 0
        setScreen { MovieErrorScreen(onOkClick = { oks++ }) }

        rule.onNodeWithText("OK").performClick()

        assertEquals(1, oks)
        rule.onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test
    fun bothButtons_callTheirOwnCallback() {
        var retries = 0
        var oks = 0
        setScreen { MovieErrorScreen(onRetryClick = { retries++ }, onOkClick = { oks++ }) }

        rule.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
        assertEquals(0, oks)

        rule.onNodeWithText("OK").performClick()
        assertEquals(1, oks)
        assertEquals(1, retries)
    }

    @Test
    fun customButtonLabels_areShown() {
        setScreen {
            MovieErrorScreen(
                onRetryClick = {},
                onOkClick = {},
                retryLabel = "Reload",
                okLabel = "Close"
            )
        }

        rule.onNodeWithText("Reload").assertIsDisplayed()
        rule.onNodeWithText("Close").assertIsDisplayed()
    }

    @Test
    fun backButton_showsAndClicks_whenOnBackClickSet() {
        var backs = 0
        setScreen { MovieErrorScreen(onBackClick = { backs++ }) }

        rule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backs)
    }

    @Test
    fun longSubtitle_buttonsStayVisible() {
        setScreen {
            MovieErrorScreen(
                subtitle = "Long text. ".repeat(200),
                onRetryClick = {},
                onOkClick = {}
            )
        }

        rule.onNodeWithText("Try again").assertIsDisplayed()
        rule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun message_isVerticallyCentered() {
        setScreen { MovieErrorScreen(icon = null, onRetryClick = {}) }

        val root = rule.onRoot().getUnclippedBoundsInRoot()
        val title = rule.onNodeWithText(defaultTitle).getUnclippedBoundsInRoot()
        // Not pinned under the toolbar: the title sits well inside the middle third of the screen.
        assertTrue(
            "title top ${title.top} should be below a third of ${root.bottom}",
            title.top > root.bottom / 3
        )
    }

    @Test
    fun title_isHeading() {
        setScreen { MovieErrorScreen() }

        rule.onNodeWithText(defaultTitle)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun toolbarAction_showsAndClicks() {
        var clicks = 0
        setScreen {
            MovieErrorScreen(
                actions = persistentListOf(ToolbarAction(Icons.Default.Settings, "Settings") { clicks++ })
            )
        }

        rule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(1, clicks)
    }
}
