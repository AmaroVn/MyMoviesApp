package com.andura.movie.list.presentation

import SearchMovieUiModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.movie.list.presentation.viewmodel.MovieListViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun MovieListScreen(
    movieListViewModel: MovieListViewModel,
    featureName: String,
    onBackClick: () -> Unit,
    onNavigate: (NavKey) -> Unit = {}
) {
    ObserverEvents(movieListViewModel, onNavigate)

    val searchQuery by movieListViewModel.searchQuery.collectAsStateWithLifecycle()
    val isRefreshing by movieListViewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoadingMore by movieListViewModel.isLoadingMore.collectAsStateWithLifecycle()

    val movies: LazyPagingItems<SearchMovieUiModel> = movieListViewModel.filteredMovies.collectAsLazyPagingItems()

    Scaffold(
        modifier = Modifier,
        topBar = {
            MovieToolbar(
                title = stringResource(featureTitleRes(featureName)),
                onBackClick = onBackClick
            )
        },
        content = { padding ->
            Body(
                modifier = Modifier.padding(padding),
                movies = movies,
                searchQuery = searchQuery,
                isRefreshing = isRefreshing,
                isLoadingMore = isLoadingMore,
                onQueryChanged = { query -> movieListViewModel.onQueryChanged(query) },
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

@Composable
private fun ObserverEvents(
    movieListViewModel: MovieListViewModel,
    onNavigate: (NavKey) -> Unit = {}
) {
    LaunchedEffect(Unit) {
        launch {
            movieListViewModel.event.collectLatest { event ->
                handleEvents(event, onNavigate)
            }
        }
    }
}

private fun handleEvents(event: MovieListEvent, onNavigate: (NavKey) -> Unit) {
    when(event) {
        is MovieListEvent.Navigate -> {
            onNavigate(event.navKey)
        }
    }
}

@Composable
fun Body(
    modifier: Modifier,
    movies: LazyPagingItems<SearchMovieUiModel>,
    searchQuery: String,
    isRefreshing: Boolean = false,
    isLoadingMore: Boolean = false,
    onQueryChanged: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onMovieClick: (SearchMovieUiModel) -> Unit = {}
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
                onQueryChanged(query)
            },
            onRefresh = { onRefresh() },
            onMovieClick = { movie ->
                onMovieClick(movie)
            }
        )
    }
}
