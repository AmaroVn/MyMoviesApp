package com.andura.designsystem.settings

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.andura.designsystem.theme.MovieAppTheme

/**
 * A settings row: [title] with a short [description] below it and a switch on the right.
 * The whole row toggles the switch and reads as a single switch for accessibility services.
 */
@Composable
fun SettingsSwitchItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = MovieAppTheme.dimens
    val colors = MovieAppTheme.colors
    val typography = MovieAppTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = dimens.spacing16, vertical = dimens.spacing16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spacing16)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.spacing4)
        ) {
            Text(text = title, style = typography.title01Style, color = colors.text)
            Text(text = description, style = typography.bodyText02Style, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            // The row handles the toggle so the whole row is one touch target.
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = colors.secondary)
        )
    }
}

@Preview(name = "Off")
@Preview(name = "Off (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsSwitchItemOffPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) {
        SettingsSwitchItem(
            title = "Dark mode",
            description = "Use a dark theme across the app",
            checked = false,
            onCheckedChange = {},
            modifier = Modifier.background(MovieAppTheme.colors.surface)
        )
    }
}

@Preview(name = "On")
@Preview(name = "On (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsSwitchItemOnPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) {
        SettingsSwitchItem(
            title = "Dark mode",
            description = "Use a dark theme across the app",
            checked = true,
            onCheckedChange = {},
            modifier = Modifier.background(MovieAppTheme.colors.surface)
        )
    }
}
