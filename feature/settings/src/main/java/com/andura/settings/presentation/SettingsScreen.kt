package com.andura.settings.presentation

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.settings.R

/** User configuration screen. Empty for now: settings are added here as they're built. */
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MovieAppTheme.colors.surface,
        topBar = {
            MovieToolbar(
                title = stringResource(R.string.settings_title),
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        )
    }
}

@Preview(name = "Settings")
@Preview(name = "Settings (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) {
        SettingsScreen(onBackClick = {})
    }
}
