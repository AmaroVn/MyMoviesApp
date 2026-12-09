package com.andura.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andura.designsystem.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        state: SettingsViewState = SettingsViewState(isLoaded = true),
        onAction: (SettingsViewAction) -> Unit = {},
        onBackClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            MovieAppTheme { SettingsContent(state = state, onAction = onAction, onBackClick = onBackClick) }
        }
    }

    @Test
    fun showsSettingsTitle() {
        setContent()

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun backButtonCallsOnBackClick() {
        var backClicked = false
        setContent(onBackClick = { backClicked = true })

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertTrue(backClicked)
    }

    @Test
    fun showsDarkModeItem() {
        setContent()

        composeRule.onNodeWithText("Dark mode").assertIsDisplayed()
        composeRule.onNodeWithText("Use a dark theme across the app").assertIsDisplayed()
    }

    @Test
    fun togglingDarkModeSendsAction() {
        var action: SettingsViewAction? = null
        setContent(state = SettingsViewState(darkMode = false, isLoaded = true), onAction = { action = it })

        composeRule.onNodeWithText("Dark mode").performClick()

        assertEquals(SettingsViewAction.DarkModeToggled(true), action)
    }

    @Test
    fun hidesDarkModeItemUntilLoaded() {
        setContent(state = SettingsViewState(isLoaded = false))

        composeRule.onNodeWithText("Dark mode").assertDoesNotExist()
    }
}
