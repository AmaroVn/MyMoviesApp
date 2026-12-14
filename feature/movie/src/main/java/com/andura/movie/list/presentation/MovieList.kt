package com.andura.movie.list.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.andura.designsystem.error.MovieErrorScreen
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.movie.list.presentation.viewmodel.MovieListViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MovieListScreen(
    movieListViewModel: MovieListViewModel,
    featureName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigate: (NavKey) -> Unit = {}
) {
    // The effect below outlives recompositions, so always call the latest callback.
    val currentOnNavigate by rememberUpdatedState(onNavigate)
    LaunchedEffect(Unit) {
        movieListViewModel.event.collectLatest { event ->
            handleEvents(event, currentOnNavigate)
        }
    }

    val searchQuery by movieListViewModel.searchQuery.collectAsStateWithLifecycle()
    val isRefreshing by movieListViewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoadingMore by movieListViewModel.isLoadingMore.collectAsStateWithLifecycle()

    val movies: LazyPagingItems<MovieListItem> = movieListViewModel.filteredMovies.collectAsLazyPagingItems()

    val title = stringResource(featureTitleRes(featureName))

    // The query being loaded (after the search debounce), and the one whose results are on
    // screen, recorded each time a load finishes.
    val pagingQuery by movieListViewModel.pagingQuery.collectAsStateWithLifecycle()
    var loadedQuery by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(movies.loadState) {
        if (movies.loadState.refresh is LoadState.NotLoading) loadedQuery = pagingQuery
    }

    if (isInitialLoadError(movies.loadState.refresh, movies.itemCount, pagingQuery, loadedQuery)) {
        MovieErrorScreen(
            modifier = modifier,
            toolbarTitle = title,
            onBackClick = onBackClick,
            onRetryClick = { movies.retry() }
        )
    } else Scaffold(
        modifier = modifier,
        topBar = {
            MovieToolbar(title = title, onBackClick = onBackClick)
        },
        content = { padding ->
            Body(
                modifier = Modifier.padding(padding),
                movies = movies,
                searchQuery = searchQuery,
                isRefreshing = isRefreshing,
                isLoadingMore = isLoadingMore,
                onQueryChange = { query -> movieListViewModel.onQueryChanged(query) },
                onRefresh = { movieListViewModel.refresh(featureName) },
                onMovieClick = { movie -> movieListViewModel.handleMovieClick(movie) }
            )
        }
    )

    LaunchedEffect(movies.loadState) {
        movieListViewModel.updateLoadStates(movies.loadState)
    }

    LaunchedEffect(Unit) {
        movieListViewModel.loadData(featureName)
    }
}

/**
 * Whether the list's first page failed, so the whole list is replaced by the error screen.
 *
 * Paging keeps the previous items on screen while a new load runs, so visible items don't mean
 * the failed load had any: they may belong to an older search. The error screen shows when
 * nothing is shown, or when what's shown was loaded for a different query ([loadedQuery]). A
 * failed pull-to-refresh of the same query keeps its items.
 */
internal fun isInitialLoadError(
    refresh: LoadState,
    itemCount: Int,
    searchQuery: String,
    loadedQuery: String?
): Boolean = refresh is LoadState.Error && (itemCount == 0 || loadedQuery != searchQuery)

private fun handleEvents(event: MovieListEvent, onNavigate: (NavKey) -> Unit) {
    when(event) {
        is MovieListEvent.Navigate -> {
            onNavigate(event.navKey)
        }
    }
}

@Composable
fun Body(
    movies: LazyPagingItems<MovieListItem>,
    searchQuery: String,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    isLoadingMore: Boolean = false,
    onQueryChange: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onMovieClick: (MovieListItem) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxHeight()
    ) {
        SearchScreen(
            searchQuery = searchQuery,
            movies = movies,
            isRefreshing = isRefreshing,
            isLoadingMore = isLoadingMore,
            onQueryChange = { query ->
                onQueryChange(query)
            },
            onRefresh = { onRefresh() },
            onMovieClick = { movie ->
                onMovieClick(movie)
            }
        )
    }
}
