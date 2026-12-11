package com.andura.mymoviesapp.presentation.adaptive

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.metadata
import com.andura.navigation.keys.movie.MovieNav

object ListPaneKey : NavMetadataKey<Boolean>
object DetailPaneKey : NavMetadataKey<Boolean>

/** Marks an entry that can be shown as the list pane of the list-detail split. */
fun listPane(): Map<String, Any> = metadata { put(ListPaneKey, true) }

/** Marks an entry that can be shown as the detail pane of the list-detail split. */
fun detailPane(): Map<String, Any> = metadata { put(DetailPaneKey, true) }

/** The panes to show side by side; [detail] is null when the placeholder should show. */
data class ListDetailPanes<T : Any>(val list: NavEntry<T>, val detail: NavEntry<T>?)

/**
 * Picks the panes for a wide window: the list alone when it is on top, or the list plus the
 * detail sitting directly on top of it. Anything else (e.g. a detail opened from Home) is not split.
 */
fun <T : Any> selectListDetailPanes(entries: List<NavEntry<T>>, isWide: Boolean): ListDetailPanes<T>? {
    val top = entries.lastOrNull()
    val below = entries.getOrNull(entries.lastIndex - 1)
    return when {
        !isWide || top == null -> null
        top.metadata.contains(ListPaneKey) -> ListDetailPanes(list = top, detail = null)
        top.metadata.contains(DetailPaneKey) && below != null && below.metadata.contains(ListPaneKey) ->
            ListDetailPanes(list = below, detail = top)
        else -> null
    }
}

/**
 * Opens a movie detail from the list. A detail already sitting directly on top of the list is
 * replaced, so tapping through movies in the split never stacks details.
 */
fun MutableList<NavKey>.openMovieDetail(detail: MovieNav.MovieDetail) {
    if (lastOrNull() is MovieNav.MovieDetail && getOrNull(lastIndex - 1) is MovieNav.MovieList) {
        removeAt(lastIndex)
    }
    add(detail)
}
