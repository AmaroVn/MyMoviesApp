package com.andura.designsystem.error

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andura.designsystem.R
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.designsystem.toolbar.ToolbarAction
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

const val MOVIE_ERROR_ICON_TEST_TAG = "MovieErrorIcon"

private val ErrorIconSize = 64.dp
private val ButtonMinHeight = 48.dp

/**
 * Default full-screen error state: a toolbar, an optional centered [icon], a [title] and a
 * [subtitle], and up to two buttons pinned to the bottom.
 *
 * Every optional part follows the same rule: a `null` value hides it.
 *
 * @param icon decorative icon above the title; `null` shows none.
 * @param toolbarTitle optional title centered in the toolbar.
 * @param onBackClick shows the toolbar back button when not null.
 * @param actions up to two toolbar icon buttons on the right (see [MovieToolbar]).
 * @param onRetryClick shows the filled retry button when not null.
 * @param onOkClick shows the outlined OK button when not null.
 */
@Composable
fun MovieErrorScreen(
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Outlined.ErrorOutline,
    title: String = stringResource(R.string.error_default_title),
    subtitle: String = stringResource(R.string.error_default_subtitle),
    toolbarTitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: ImmutableList<ToolbarAction> = persistentListOf(),
    onRetryClick: (() -> Unit)? = null,
    onOkClick: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.error_retry),
    okLabel: String = stringResource(R.string.error_ok)
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieAppTheme.colors.surface)
            // At the root (after background) so the message never scrolls under the navigation
            // bar, even when there are no buttons.
            .navigationBarsPadding()
    ) {
        MovieToolbar(title = toolbarTitle, onBackClick = onBackClick, actions = actions)
        ErrorMessage(
            icon = icon,
            title = title,
            subtitle = subtitle,
            // Takes the space left by the toolbar and buttons, so the buttons are never pushed
            // off screen by a long subtitle or a large font scale.
            modifier = Modifier.weight(1f)
        )
        if (onRetryClick != null || onOkClick != null) {
            ErrorButtons(
                onRetryClick = onRetryClick,
                onOkClick = onOkClick,
                retryLabel = retryLabel,
                okLabel = okLabel
            )
        }
    }
}

@Composable
private fun ErrorMessage(
    icon: ImageVector?,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val dimens = MovieAppTheme.dimens
    val colors = MovieAppTheme.colors
    val typography = MovieAppTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.spacing16, vertical = dimens.spacing16),
        verticalArrangement = Arrangement.spacedBy(dimens.spacing8, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                // Decorative: the title carries the meaning.
                contentDescription = null,
                tint = colors.secondary,
                modifier = Modifier
                    .size(ErrorIconSize)
                    .testTag(MOVIE_ERROR_ICON_TEST_TAG)
            )
        }
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = typography.title01Style,
            color = colors.text,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = typography.bodyText02Style,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorButtons(
    onRetryClick: (() -> Unit)?,
    onOkClick: (() -> Unit)?,
    retryLabel: String,
    okLabel: String,
    modifier: Modifier = Modifier
) {
    val dimens = MovieAppTheme.dimens
    val colors = MovieAppTheme.colors
    val labelStyle = MovieAppTheme.typography.label03Style
    val buttonModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = ButtonMinHeight)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimens.spacing16),
        verticalArrangement = Arrangement.spacedBy(dimens.spacing8)
    ) {
        if (onRetryClick != null) {
            Button(
                onClick = onRetryClick,
                modifier = buttonModifier,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.secondary,
                    // Surface contrasts with secondary in both themes (white on pink, near-black
                    // on light pink).
                    contentColor = colors.surface
                )
            ) {
                Text(text = retryLabel, style = labelStyle)
            }
        }
        if (onOkClick != null) {
            OutlinedButton(
                onClick = onOkClick,
                modifier = buttonModifier,
                border = BorderStroke(1.dp, colors.textSecondary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text(text = okLabel, style = labelStyle)
            }
        }
    }
}

@Composable
private fun PreviewTheme(content: @Composable () -> Unit) {
    MovieAppTheme(darkTheme = isSystemInDarkTheme(), content = content)
}

@Preview(name = "All options")
@Preview(name = "All options (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieErrorScreenAllOptionsPreview() {
    PreviewTheme {
        MovieErrorScreen(
            icon = Icons.Outlined.CloudOff,
            toolbarTitle = "Upcoming movies",
            onBackClick = {},
            onRetryClick = {},
            onOkClick = {}
        )
    }
}

@Preview(name = "No icon")
@Preview(name = "No icon (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieErrorScreenNoIconPreview() {
    PreviewTheme {
        MovieErrorScreen(icon = null, onBackClick = {}, onRetryClick = {}, onOkClick = {})
    }
}

@Preview(name = "Retry only")
@Preview(name = "Retry only (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieErrorScreenRetryOnlyPreview() {
    PreviewTheme { MovieErrorScreen(onBackClick = {}, onRetryClick = {}) }
}

@Preview(name = "No buttons")
@Preview(name = "No buttons (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieErrorScreenNoButtonsPreview() {
    PreviewTheme { MovieErrorScreen(onBackClick = {}) }
}

@Preview(name = "With action")
@Preview(name = "With action (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieErrorScreenWithActionPreview() {
    PreviewTheme {
        MovieErrorScreen(
            toolbarTitle = "MyMoviesApp",
            actions = persistentListOf(ToolbarAction(Icons.Default.Settings, "Settings") {}),
            onRetryClick = {}
        )
    }
}
