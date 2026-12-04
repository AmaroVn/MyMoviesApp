package com.andura.mymoviesapp.presentation.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.andura.designsystem.adaptive.LocalInDetailPane
import com.andura.designsystem.theme.MovieAppTheme

/** Windows at least this wide show the list and the detail side by side. */
private val ExpandedWidth = 840.dp

/** List on the left third, detail (or [placeholder]) on the right two thirds. */
class ListDetailScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val listEntry: NavEntry<T>,
    val detailEntry: NavEntry<T>?,
    val placeholder: @Composable () -> Unit
) : Scene<T> {

    override val entries: List<NavEntry<T>> = listOfNotNull(listEntry, detailEntry)

    override val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxHeight()) {
                listEntry.Content()
            }
            Box(
                Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MovieAppTheme.colors.background)
            )
            Box(Modifier.weight(2f).fillMaxHeight()) {
                if (detailEntry != null) {
                    CompositionLocalProvider(LocalInDetailPane provides true) {
                        detailEntry.Content()
                    }
                } else {
                    placeholder()
                }
            }
        }
    }

    // Scenes must compare by value: NavDisplay animates whenever the scene is not equal to the current one.
    // The placeholder is left out on purpose; it is a stable composable that never changes per scene.
    override fun equals(other: Any?): Boolean =
        other is ListDetailScene<*> &&
            key == other.key &&
            previousEntries == other.previousEntries &&
            listEntry == other.listEntry &&
            detailEntry == other.detailEntry

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + previousEntries.hashCode()
        result = 31 * result + listEntry.hashCode()
        result = 31 * result + (detailEntry?.hashCode() ?: 0)
        return result
    }
}

/** Splits list and detail on wide windows; returns null (single pane) otherwise. */
class ListDetailSceneStrategy<T : Any>(
    val isWide: Boolean,
    private val placeholder: @Composable () -> Unit
) : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val panes = selectListDetailPanes(entries, isWide) ?: return null
        return ListDetailScene(
            // Keyed on the list so a new detail swaps in place and the list is not recreated.
            key = panes.list.contentKey,
            previousEntries = entries.dropLast(1),
            listEntry = panes.list,
            detailEntry = panes.detail,
            placeholder = placeholder
        )
    }
}

@Composable
fun <T : Any> rememberListDetailSceneStrategy(
    placeholder: @Composable () -> Unit
): ListDetailSceneStrategy<T> {
    val windowInfo = LocalWindowInfo.current
    // Derived so a resize only recomposes callers when the window crosses the breakpoint.
    val isWide by remember(windowInfo) {
        derivedStateOf { windowInfo.containerDpSize.width >= ExpandedWidth }
    }
    val currentPlaceholder by rememberUpdatedState(placeholder)
    return remember(isWide) { ListDetailSceneStrategy(isWide) { currentPlaceholder() } }
}
