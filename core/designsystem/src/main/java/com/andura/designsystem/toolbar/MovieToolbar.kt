package com.andura.designsystem.toolbar

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andura.designsystem.theme.MovieAppTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

const val MOVIE_TOOLBAR_TEST_TAG = "MovieToolbar"

private const val MAX_TOOLBAR_ACTIONS = 2
private val ToolbarHeight = 56.dp

/**
 * App top bar: an optional back button on the left, an optional title centered on
 * the full bar width, and up to two circle icon buttons on the right.
 *
 * @param onBackClick shows the back button when not null.
 * @param actions at most two; more is a programming error.
 */
@Composable
fun MovieToolbar(
    modifier: Modifier = Modifier,
    title: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: ImmutableList<ToolbarAction> = persistentListOf()
) {
    require(actions.size <= MAX_TOOLBAR_ACTIONS) {
        "MovieToolbar supports at most $MAX_TOOLBAR_ACTIONS actions, got ${actions.size}"
    }
    val dimens = MovieAppTheme.dimens

    Layout(
        modifier = modifier
            .testTag(MOVIE_TOOLBAR_TEST_TAG)
            .background(MovieAppTheme.colors.surface)
            .statusBarsPadding()
            .height(ToolbarHeight)
            .padding(horizontal = dimens.spacing16),
        content = {
            Box {
                if (onBackClick != null) {
                    MovieCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBackClick
                    )
                }
            }
            Box(contentAlignment = Alignment.Center) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MovieAppTheme.typography.title01Style,
                        color = MovieAppTheme.colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spacing8)) {
                actions.forEach { action ->
                    MovieCircleIconButton(
                        icon = action.icon,
                        contentDescription = action.contentDescription,
                        onClick = action.onClick
                    )
                }
            }
        }
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val leading = measurables[0].measure(loose)
        val trailing = measurables[2].measure(loose)
        // Reserve the same width on both sides so the title is centered on the whole bar.
        val side = maxOf(leading.width, trailing.width)
        val titlePlaceable = if (constraints.hasBoundedWidth) {
            val titleWidth = (constraints.maxWidth - 2 * side).coerceAtLeast(0)
            measurables[1].measure(loose.copy(minWidth = titleWidth, maxWidth = titleWidth))
        } else {
            // e.g. inside a horizontal scroll: size to the title instead of the available width.
            measurables[1].measure(loose)
        }
        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            2 * side + titlePlaceable.width
        }

        layout(width, constraints.maxHeight) {
            fun centerY(height: Int) = (constraints.maxHeight - height) / 2
            leading.placeRelative(0, centerY(leading.height))
            titlePlaceable.placeRelative(side, centerY(titlePlaceable.height))
            trailing.placeRelative(width - trailing.width, centerY(trailing.height))
        }
    }
}

@Composable
private fun PreviewTheme(content: @Composable () -> Unit) {
    MovieAppTheme(darkTheme = isSystemInDarkTheme(), content = content)
}

@Preview(name = "Back + title")
@Preview(name = "Back + title (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieToolbarBackTitlePreview() {
    PreviewTheme { MovieToolbar(title = "Popular movies", onBackClick = {}) }
}

@Preview(name = "Title only")
@Preview(name = "Title only (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieToolbarTitlePreview() {
    PreviewTheme { MovieToolbar(title = "Popular movies") }
}

@Preview(name = "Back + title + actions")
@Preview(name = "Back + title + actions (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieToolbarActionsPreview() {
    PreviewTheme {
        MovieToolbar(
            title = "Popular movies",
            onBackClick = {},
            actions = persistentListOf(
                ToolbarAction(Icons.Default.FilterList, "Filter") {},
                ToolbarAction(Icons.Default.GridView, "Grid") {}
            )
        )
    }
}

@Preview(name = "Long title")
@Preview(name = "Long title (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieToolbarLongTitlePreview() {
    PreviewTheme {
        MovieToolbar(
            title = "The Lord of the Rings: The Return of the King",
            onBackClick = {},
            actions = persistentListOf(ToolbarAction(Icons.Default.FilterList, "Filter") {})
        )
    }
}
