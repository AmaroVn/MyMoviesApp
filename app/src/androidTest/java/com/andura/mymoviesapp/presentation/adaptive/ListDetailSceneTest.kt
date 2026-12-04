package com.andura.mymoviesapp.presentation.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import com.andura.designsystem.adaptive.LocalInDetailPane
import com.andura.designsystem.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ListDetailSceneTest {

    @get:Rule
    val rule = createComposeRule()

    private var listInPane: Boolean? = null
    private var detailInPane: Boolean? = null

    private val listEntry = NavEntry<Any>("list", metadata = listPane()) {
        listInPane = LocalInDetailPane.current
        Box(Modifier.fillMaxSize().testTag("list"))
    }
    private val detailEntry = NavEntry<Any>("detail", metadata = detailPane()) {
        detailInPane = LocalInDetailPane.current
        Box(Modifier.fillMaxSize().testTag("detail"))
    }

    private fun showScene(detail: NavEntry<Any>?) {
        val scene = ListDetailScene(
            key = "list",
            previousEntries = emptyList(),
            listEntry = listEntry,
            detailEntry = detail,
            placeholder = { BasicText("placeholder") }
        )
        rule.setContent {
            MovieAppTheme { Box(Modifier.requiredSize(900.dp, 600.dp)) { scene.content() } }
        }
    }

    @Test
    fun listAndDetailSplitOneToTwo() {
        showScene(detailEntry)

        val list = rule.onNodeWithTag("list").getUnclippedBoundsInRoot()
        val detail = rule.onNodeWithTag("detail").getUnclippedBoundsInRoot()
        val share = (900f - 1f) / 3f
        assertEquals(share, (list.right - list.left).value, 1f)
        assertEquals(2 * share, (detail.right - detail.left).value, 1f)
        assertTrue("detail is right of list", detail.left >= list.right)
    }

    @Test
    fun showsPlaceholderWithoutDetail() {
        showScene(detail = null)

        rule.onNodeWithText("placeholder").assertIsDisplayed()
        rule.onNodeWithTag("detail").assertDoesNotExist()
    }

    @Test
    fun detailSeesInDetailPaneFlag() {
        showScene(detailEntry)
        rule.waitForIdle()

        assertEquals(true, detailInPane)
        assertFalse(listInPane!!)
    }
}
