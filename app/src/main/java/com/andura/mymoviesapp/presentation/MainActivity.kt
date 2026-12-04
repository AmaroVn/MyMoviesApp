package com.andura.mymoviesapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.home.presentation.HomeScreen
import com.andura.home.presentation.viewmodel.BestMoviesViewModel
import com.andura.home.presentation.viewmodel.DiscoverMoviesViewModel
import com.andura.home.presentation.viewmodel.NowPlayingMoviesViewModel
import com.andura.home.presentation.viewmodel.UpcomingMoviesViewModel
import com.andura.movie.detail.presentation.MovieDetailsScreen
import com.andura.movie.list.presentation.MovieListScreen
import com.andura.navigation.keys.home.HomeNav
import com.andura.navigation.keys.movie.MovieNav
import org.koin.androidx.compose.koinViewModel

class MainActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieAppTheme {
                StartNavigation()
            }
        }
    }
}

@Composable
fun StartNavigation() {
    val backStack = rememberNavBackStack(elements = listOf(HomeNav.Home).toTypedArray())
    // Never pop the root: a quick double tap on a back button would otherwise empty the stack.
    val popBackStack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            val upcomingViewModel: UpcomingMoviesViewModel = koinViewModel()
            val bestMoviesViewModel: BestMoviesViewModel = koinViewModel()
            val nowPlayingMoviesViewModel: NowPlayingMoviesViewModel = koinViewModel()
            val discoverMoviesViewModel: DiscoverMoviesViewModel = koinViewModel()
            entry<HomeNav.Home> {
                HomeScreen(
                    upcomingViewModel,
                    bestMoviesViewModel,
                    nowPlayingMoviesViewModel,
                    discoverMoviesViewModel,
                    onNavigate = { backStack.add(it) }
                )
            }
            entry<MovieNav.MovieDetail> { item ->
                MovieDetailsScreen(
                    title = item.title,
                    rating = item.rating,
                    year = item.year,
                    duration = item.duration,
                    synopsis = item.synopsis,
                    backdropUrl = item.backdropUrl,
                    onBackClick = popBackStack,
                    onShareClick = {}
                )
            }
            entry<MovieNav.MovieList> { item ->
                MovieListScreen(
                    movieListViewModel = koinViewModel(),
                    featureName = item.feature,
                    onBackClick = popBackStack,
                    onNavigate = { backStack.add(it) }
                )
            }
        },
        onBack = popBackStack
    )
}