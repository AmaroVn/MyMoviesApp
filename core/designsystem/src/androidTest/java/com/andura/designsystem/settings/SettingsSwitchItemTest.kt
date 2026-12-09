package com.andura.designsystem.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andura.designsystem.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsSwitchItemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setItem(checked: Boolean, onCheckedChange: (Boolean) -> Unit = {}) {
        composeRule.setContent {
            MovieAppTheme {
                SettingsSwitchItem(
                    title = "Dark mode",
                    description = "Use a dark theme across the app",
                    checked = checked,
                    onCheckedChange = onCheckedChange
                )
            }
        }
    }

    @Test
    fun showsTitleAndDescription() {
        setItem(checked = false)

        composeRule.onNodeWithText("Dark mode").assertIsDisplayed()
        composeRule.onNodeWithText("Use a dark theme across the app").assertIsDisplayed()
    }

    @Test
    fun tappingRowTogglesFromOffToOn() {
        var received: Boolean? = null
        setItem(checked = false) { received = it }

        composeRule.onNodeWithText("Dark mode").performClick()

        assertEquals(true, received)
    }

    @Test
    fun rowIsASwitchThatIsOffWhenUnchecked() {
        setItem(checked = false)

        composeRule.onNode(isToggleable()).assertIsOff()
    }

    @Test
    fun rowIsASwitchThatIsOnWhenChecked() {
        setItem(checked = true)

        composeRule.onNode(isToggleable()).assertIsOn()
    }
}
