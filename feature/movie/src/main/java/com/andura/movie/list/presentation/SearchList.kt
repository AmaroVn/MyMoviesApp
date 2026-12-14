package com.andura.movie.list.presentation

import com.andura.designsystem.search.SearchMovieItem
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.andura.designsystem.search.MovieSearchBar
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.R as DesignR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchQuery: String,
    movies: LazyPagingItems<MovieListItem>,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onMovieClick: (MovieListItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val isAppending = movies.loadState.append is LoadState.Loading || isLoadingMore

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieAppTheme.colors.surface)
    ) {
        MovieSearchBar(
            query = searchQuery,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    count = movies.itemCount,
                    key = { index ->
                        movies.peek(index)?.let { item ->
                            "${item.ui.id}_$index"
                        } ?: index
                    }
                ) { index ->
                    movies[index]?.let { item ->
                        SearchMovieItem(
                            movie = item.ui,
                            onMovieClick = { onMovieClick(item) }
                        )
                    }
                }

                // A later page failed: keep the list and offer a retry at the bottom.
                if (movies.loadState.append is LoadState.Error) {
                    item(key = "append_retry") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(onClick = { movies.retry() }) {
                                Text(
                                    text = stringResource(DesignR.string.error_retry),
                                    color = MovieAppTheme.colors.secondary
                                )
                            }
                        }
                    }
                }

                // Indicador visual de carregamento de nova página na parte inferior
                if (isAppending) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MovieAppTheme.colors.secondary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
