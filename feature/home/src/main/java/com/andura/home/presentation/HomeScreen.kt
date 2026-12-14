package com.andura.home.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import com.andura.designsystem.error.MovieErrorScreen
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.MovieToolbar
import com.andura.designsystem.toolbar.ToolbarAction
import com.andura.home.R
import com.andura.home.presentation.component.MovieLoadingState
import com.andura.home.presentation.component.MoviesSection
import com.andura.home.presentation.component.UpcomingLoadingState
import com.andura.home.presentation.component.UpcomingMoviesSection
import com.andura.home.presentation.viewmodel.BestMoviesViewModel
import com.andura.home.presentation.viewmodel.DiscoverMoviesViewModel
import com.andura.home.presentation.viewmodel.FavoriteMoviesViewModel
import com.andura.home.presentation.viewmodel.NowPlayingMoviesViewModel
import com.andura.home.presentation.viewmodel.UpcomingMoviesViewModel
import com.andura.models.Movie
import com.andura.models.mock
import com.andura.navigation.keys.settings.SettingsNav
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    favoriteMoviesViewModel: FavoriteMoviesViewModel,
    upcomingMoviesViewModel: UpcomingMoviesViewModel,
    bestMoviesViewModel: BestMoviesViewModel,
    nowPlayingMoviesViewModel: NowPlayingMoviesViewModel,
    discoverMoviesViewModel: DiscoverMoviesViewModel,
    modifier: Modifier = Modifier,
    onNavigate: (NavKey) -> Unit = {}
) {
    // The effect below outlives recompositions, so always call the latest callback.
    val currentOnNavigate by rememberUpdatedState(onNavigate)
    LaunchedEffect(Unit) {
        launch {
            favoriteMoviesViewModel.event.collectLatest { event ->
                handleEvents(event, currentOnNavigate)
            }
        }
        launch {
            upcomingMoviesViewModel.event.collectLatest { event ->
                handleEvents(event, currentOnNavigate)
            }
        }
        launch {
            nowPlayingMoviesViewModel.event.collectLatest { event ->
                handleEvents(event, currentOnNavigate)
            }
        }
        launch {
            discoverMoviesViewModel.event.collectLatest { event ->
                handleEvents(event, currentOnNavigate)
            }
        }
    }
    val favoriteMovies = favoriteMoviesViewModel.viewState.collectAsState()
    val upcomingMoviesViewState = upcomingMoviesViewModel.viewState.collectAsState()
    val bestMoviesViewState = bestMoviesViewModel.viewState.collectAsState()
    val nowPlayingMoviesViewState = nowPlayingMoviesViewModel.viewState.collectAsState()
    val discoverMoviesViewState = discoverMoviesViewModel.viewState.collectAsState()

    val settingsLabel = stringResource(R.string.home_settings)
    val toolbarActions = persistentListOf(
        ToolbarAction(Icons.Default.Settings, settingsLabel) { onNavigate(SettingsNav.Settings) }
    )
    val showError = shouldShowHomeError(
        upcoming = upcomingMoviesViewState.value,
        nowPlaying = nowPlayingMoviesViewState.value,
        discover = discoverMoviesViewState.value,
        favorites = favoriteMovies.value
    )

    if (showError) {
        MovieErrorScreen(
            modifier = modifier,
            toolbarTitle = appName(),
            actions = toolbarActions,
            onRetryClick = {
                upcomingMoviesViewModel.loadData()
                nowPlayingMoviesViewModel.loadData()
                discoverMoviesViewModel.loadData()
            }
        )
    } else Scaffold(
        modifier = modifier,
        topBar = {
            MovieToolbar(title = appName(), actions = toolbarActions)
        },
        content = { padding ->
            Body(
                modifier = Modifier.padding(padding),
                favoriteMovies = favoriteMovies.value,
                onFavoriteMovieClick = {
                    favoriteMoviesViewModel.dispatchAction(HomeViewAction.MovieClicked(it))
                },
                onSeeAllFavoritesClick = {
                    favoriteMoviesViewModel.dispatchAction(HomeViewAction.SeeAllMoviesClicked)
                },
                upcomingMoviesViewState = upcomingMoviesViewState.value,
                nowPlayingMoviesViewState = nowPlayingMoviesViewState.value,
                discoverMoviesViewState = discoverMoviesViewState.value,
                onUpcomingMovieClick = {
                    upcomingMoviesViewModel.dispatchAction(
                        HomeViewAction.MovieClicked(it)
                    )
                },
                onNowPlayingMovieClick = {
                    nowPlayingMoviesViewModel.dispatchAction(
                        HomeViewAction.MovieClicked(it)
                    )
                },
                onDiscoverMovieClick = {
                    discoverMoviesViewModel.dispatchAction(
                        HomeViewAction.MovieClicked(it)
                    )
                },
                onSeeAllUpcomingClick = {
                    upcomingMoviesViewModel.dispatchAction(
                        HomeViewAction.SeeAllMoviesClicked
                    )
                },
                onSeeAllDiscoverClick = {
                    discoverMoviesViewModel.dispatchAction(
                        HomeViewAction.SeeAllMoviesClicked
                    )
                },
                onSeeAllNowPlayingClick = {
                    nowPlayingMoviesViewModel.dispatchAction(
                        HomeViewAction.SeeAllMoviesClicked
                    )
                }
            )
        }
    )
    LaunchedEffect(Unit) {
        upcomingMoviesViewModel.loadData()
        nowPlayingMoviesViewModel.loadData()
        discoverMoviesViewModel.loadData()
        //bestMoviesViewModel.loadData()
    }
}

private fun handleEvents(event: HomeViewEvent, onNavigate: (NavKey) -> Unit) {
    when(event) {
        is HomeViewEvent.Navigate -> {
            onNavigate(event.navKey)
        }
    }
}

@Composable
fun Body(
    upcomingMoviesViewState: HomeViewState,
    nowPlayingMoviesViewState: HomeViewState,
    discoverMoviesViewState: HomeViewState,
    modifier: Modifier = Modifier,
    favoriteMovies: ImmutableList<Movie> = persistentListOf(),
    onFavoriteMovieClick: (Movie) -> Unit = {},
    onSeeAllFavoritesClick: () -> Unit = {},
    onUpcomingMovieClick: (Movie) -> Unit = {},
    onNowPlayingMovieClick: (Movie) -> Unit = {},
    onDiscoverMovieClick: (Movie) -> Unit = {},
    onSeeAllUpcomingClick: () -> Unit = {},
    onSeeAllNowPlayingClick: () -> Unit = {},
    onSeeAllDiscoverClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
    ) {
        SetupFavoriteMovies(favoriteMovies, onFavoriteMovieClick, onSeeAllFavoritesClick)
        SetupUpcomingMovies(upcomingMoviesViewState, onUpcomingMovieClick, onSeeAllUpcomingClick)
        SetupNowPlayingMovies(nowPlayingMoviesViewState, onNowPlayingMovieClick, onSeeAllNowPlayingClick)
        SetupDiscoverMovies(discoverMoviesViewState, onDiscoverMovieClick, onSeeAllDiscoverClick)
        // SetupBestMovies(bestMoviesViewState)
    }
}

/** "My Favorites" row: only shown once at least one movie is saved. */
@Composable
fun SetupFavoriteMovies(
    favoriteMovies: ImmutableList<Movie>,
    onFavoriteMovieClick: (Movie) -> Unit = {},
    onSeeAllFavoritesClick: () -> Unit = {}
) {
    if (favoriteMovies.isEmpty()) return
    MoviesSection(
        title = stringResource(R.string.home_favorites_title),
        movies = favoriteMovies,
        onSeeAllClick = onSeeAllFavoritesClick,
        onMovieClick = onFavoriteMovieClick
    )
}

@Composable
fun SetupUpcomingMovies(
    upcomingMoviesViewState: HomeViewState,
    onUpcomingMovieClick: (Movie) -> Unit = {},
    onSeeAllUpcomingClick: () -> Unit = {}
) {
    when(upcomingMoviesViewState) {
        is HomeViewState.Content -> {
            val upcomingMovies = remember { upcomingMoviesViewState.upcomingMovies }
            UpcomingMoviesSection(
                movies = upcomingMovies,
                onSeeAllClick = {
                    onSeeAllUpcomingClick()
                },
                onMovieClick = { onUpcomingMovieClick(it) } ,
                onSaveMovieClick = {},
            )
        }
        HomeViewState.Loading -> {
            UpcomingLoadingState()
        }
        // A failed row is hidden; the rest of the home still shows.
        HomeViewState.Error -> Unit
    }
}

@Composable
fun SetupNowPlayingMovies(
    nowPlayingMoviesViewState: HomeViewState,
    onNowPlayingMovieClick: (Movie) -> Unit = {},
    onSeeAllNowPlayingClick: () -> Unit = {}
) {
    when(nowPlayingMoviesViewState) {
        is HomeViewState.Content -> {
            val nowPlayingViewState = remember { nowPlayingMoviesViewState.nowPlayingMovies }
            MoviesSection(
                title = "Now Playing",
                movies = nowPlayingViewState,
                onSeeAllClick = { onSeeAllNowPlayingClick() },
                onMovieClick = {
                    onNowPlayingMovieClick(it)
                }
            )
        }
        HomeViewState.Loading -> {
            MovieLoadingState("Now Playing")
        }
        // A failed row is hidden; the rest of the home still shows.
        HomeViewState.Error -> Unit
    }
}

@Composable
fun SetupDiscoverMovies(
    discoverMoviesViewState: HomeViewState,
    onDiscoverMovieClick: (Movie) -> Unit = {},
    onSeeAllDiscoverClick: () -> Unit = {}
) {
    when(discoverMoviesViewState) {
        is HomeViewState.Content -> {
            val discoverMovies = remember { discoverMoviesViewState.discoverMovies }
            MoviesSection(
                title = "Discover Movies",
                movies = discoverMovies,
                onSeeAllClick = {
                    onSeeAllDiscoverClick()
                },
                onMovieClick = {
                    onDiscoverMovieClick(it)
                },
            )
        }
        HomeViewState.Loading -> {
            MovieLoadingState("Discover Movies")
        }
        // A failed row is hidden; the rest of the home still shows.
        HomeViewState.Error -> Unit
    }
}

@Composable
fun SetupBestMovies(bestMoviesViewState: HomeViewState) {
    when(bestMoviesViewState) {
        is HomeViewState.Content -> {
            val bestMovies = remember { bestMoviesViewState.bestMovies }
            MoviesSection(
                title = "Best Movies",
                movies = bestMovies,
                onSeeAllClick = {},
                onMovieClick = {},
            )
        }
        HomeViewState.Loading -> {
            MovieLoadingState("Best Movies")
        }
        // A failed row is hidden; the rest of the home still shows.
        HomeViewState.Error -> Unit
    }
}

@Preview(showBackground = true)
@Composable
internal fun HomePreview() {
    val movies = List(5) {
        Movie.mock()
    }.toImmutableList()
    val content = HomeViewState.Content(
        upcomingMovies = movies,
        bestMovies = movies,
        movies,
        movies
    )
    MovieAppTheme {
        Body(
            modifier = Modifier,
            upcomingMoviesViewState = content,
            nowPlayingMoviesViewState = content,
            discoverMoviesViewState = content
        )
    }
}
/** The app's launcher label, so the Home title always matches the app name. */
@Composable
private fun appName(): String {
    val context = LocalContext.current
    return remember(context) {
        context.applicationInfo.loadLabel(context.packageManager).toString()
    }
}
