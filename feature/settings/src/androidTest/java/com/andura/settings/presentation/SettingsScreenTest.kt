package com.andura.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andura.designsystem.theme.MovieAppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsSettingsTitle() {
        composeRule.setContent { MovieAppTheme { SettingsScreen(onBackClick = {}) } }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun backButtonCallsOnBackClick() {
        var backClicked = false
        composeRule.setContent { MovieAppTheme { SettingsScreen(onBackClick = { backClicked = true }) } }

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertTrue(backClicked)
    }
}
