package com.andura.designsystem.toolbar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.andura.designsystem.theme.MovieAppTheme
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovieToolbarTest {

    @get:Rule
    val rule = createComposeRule()

    private val title = "Popular movies"
    private val longTitle = "The Lord of the Rings: The Return of the King"

    private fun action(name: String, onClick: () -> Unit = {}) =
        ToolbarAction(Icons.Default.Share, name, onClick)

    private fun setToolbar(content: @Composable () -> Unit) {
        rule.setContent { MovieAppTheme { content() } }
    }

    private fun centerX(r: DpRect): Dp = (r.left + r.right) / 2

    private fun bounds(description: String) =
        rule.onNodeWithContentDescription(description).getUnclippedBoundsInRoot()

    private fun barBounds() = rule.onNodeWithTag(MOVIE_TOOLBAR_TEST_TAG).getUnclippedBoundsInRoot()

    private fun titleBounds(text: String = title) =
        rule.onNodeWithText(text).getUnclippedBoundsInRoot()

    @Test
    fun showsOnlyWhatIsProvided() {
        setToolbar { MovieToolbar(Modifier.width(360.dp), title = title) }

        rule.onNodeWithContentDescription("Back").assertDoesNotExist()
        rule.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun backClickInvokesCallback() {
        var clicks = 0
        setToolbar { MovieToolbar(Modifier.width(360.dp), title = title, onBackClick = { clicks++ }) }

        rule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun actionClicksInvokeTheirCallbacks() {
        var filter = 0
        var grid = 0
        setToolbar {
            MovieToolbar(
                Modifier.width(360.dp),
                title = title,
                actions = persistentListOf(
                    ToolbarAction(Icons.Default.FilterList, "Filter") { filter++ },
                    ToolbarAction(Icons.Default.GridView, "Grid") { grid++ }
                )
            )
        }

        rule.onNodeWithContentDescription("Filter").performClick()
        assertEquals(1 to 0, filter to grid)
        rule.onNodeWithContentDescription("Grid").performClick()
        assertEquals(1 to 1, filter to grid)
    }

    @Test
    fun titleIsCenteredWithBackOnly() {
        setToolbar { MovieToolbar(Modifier.width(360.dp), title = title, onBackClick = {}) }

        assertCentered(titleBounds(), barBounds())
    }

    @Test
    fun titleIsCenteredWithActionsOnly() {
        setToolbar {
            MovieToolbar(Modifier.width(360.dp), title = title, actions = persistentListOf(action("Filter")))
        }

        assertCentered(titleBounds(), barBounds())
    }

    @Test
    fun longTitleDoesNotOverlapButtons() {
        setToolbar {
            MovieToolbar(
                Modifier.width(360.dp),
                title = longTitle,
                onBackClick = {},
                actions = persistentListOf(action("Filter"), action("Grid"))
            )
        }

        val text = titleBounds(longTitle)
        assertTrue("title starts after back", text.left >= bounds("Back").right)
        assertTrue("title ends before first action", text.right <= bounds("Filter").left)
    }

    @Test
    fun barIs56dpWithoutTitle() {
        var statusBarHeight = 0.dp
        rule.setContent {
            statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            MovieAppTheme { MovieToolbar(Modifier.width(360.dp), onBackClick = {}) }
        }

        rule.onNodeWithTag(MOVIE_TOOLBAR_TEST_TAG).assertHeightIsEqualTo(56.dp + statusBarHeight)
    }

    @Test
    fun moreThanTwoActionsIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            setToolbar {
                MovieToolbar(
                    title = title,
                    actions = persistentListOf(action("A"), action("B"), action("C"))
                )
            }
        }
    }

    @Test
    fun backButtonIsOnTheRightInRtl() {
        setToolbar {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MovieToolbar(Modifier.width(360.dp), title = title, onBackClick = {})
            }
        }

        assertTrue("back is right of title", bounds("Back").left >= titleBounds().right)
    }

    @Test
    fun toolbarUsesDarkSurfaceInDarkTheme() {
        rule.setContent {
            MovieAppTheme(darkTheme = true) { MovieToolbar(Modifier.width(360.dp), title = title) }
        }

        val pixel = rule.onNodeWithTag(MOVIE_TOOLBAR_TEST_TAG).captureToImage().toPixelMap()[2, 2]
        assertEquals(Color(0xFF0E0E10), pixel)
    }

    @Test
    fun worksWithUnboundedWidth() {
        setToolbar {
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                MovieToolbar(title = title, onBackClick = {}, actions = persistentListOf(action("Filter")))
            }
        }

        rule.onNodeWithText(title).assertIsDisplayed()
        assertTrue("title starts after back", titleBounds().left >= bounds("Back").right)
        assertTrue("title ends before action", titleBounds().right <= bounds("Filter").left)
    }

    private fun assertCentered(inner: DpRect, outer: DpRect) {
        val delta = (centerX(inner) - centerX(outer)).value
        assertTrue("title off-center by ${delta}dp", kotlin.math.abs(delta) <= 1f)
    }
}
