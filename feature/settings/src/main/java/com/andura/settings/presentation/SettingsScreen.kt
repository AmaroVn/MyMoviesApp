package com.andura.settings.presentation

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.andura.designsystem.settings.SettingsSwitchItem
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.settings.R
import org.koin.androidx.compose.koinViewModel

/** User configuration screen: a list of settings items. */
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.viewState.collectAsState()
    SettingsContent(
        state = state,
        onAction = viewModel::dispatchAction,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    state: SettingsViewState,
    onAction: (SettingsViewAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Nothing saved yet: show (and follow) the system setting.
    val darkModeOn = state.darkMode ?: isSystemInDarkTheme()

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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Wait for the saved choice so the switch never flips from a guess to the real value.
            if (state.isLoaded) item(key = "dark_mode") {
                SettingsSwitchItem(
                    title = stringResource(R.string.settings_dark_mode_title),
                    description = stringResource(R.string.settings_dark_mode_description),
                    checked = darkModeOn,
                    onCheckedChange = { onAction(SettingsViewAction.DarkModeToggled(it)) }
                )
            }
        }
    }
}

@Preview(name = "Settings")
@Preview(name = "Settings (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsContentPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) {
        SettingsContent(state = SettingsViewState(isLoaded = true), onAction = {}, onBackClick = {})
    }
}
