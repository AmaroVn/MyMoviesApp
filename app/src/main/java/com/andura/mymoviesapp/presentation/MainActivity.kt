package com.andura.mymoviesapp.presentation

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.home.presentation.HomeScreen
import com.andura.home.presentation.viewmodel.BestMoviesViewModel
import com.andura.home.presentation.viewmodel.DiscoverMoviesViewModel
import com.andura.home.presentation.viewmodel.FavoriteMoviesViewModel
import com.andura.home.presentation.viewmodel.NowPlayingMoviesViewModel
import com.andura.home.presentation.viewmodel.UpcomingMoviesViewModel
import com.andura.movie.detail.presentation.MovieDetailPlaceholder
import com.andura.movie.detail.presentation.MovieDetailsScreen
import com.andura.movie.list.presentation.MovieListScreen
import com.andura.mymoviesapp.presentation.adaptive.detailPane
import com.andura.mymoviesapp.presentation.adaptive.listPane
import com.andura.mymoviesapp.presentation.adaptive.openMovieDetail
import com.andura.mymoviesapp.presentation.adaptive.rememberListDetailSceneStrategy
import com.andura.mymoviesapp.presentation.theme.AppThemeState
import com.andura.mymoviesapp.presentation.theme.AppThemeViewModel
import com.andura.navigation.keys.home.HomeNav
import com.andura.navigation.keys.movie.MovieNav
import com.andura.navigation.keys.settings.SettingsNav
import com.andura.settings.presentation.SettingsScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity: ComponentActivity() {
    private val themeViewModel: AppThemeViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        holdFirstFrameUntilThemeIsKnown()
        setContent {
            val themeState by themeViewModel.state.collectAsState()
            val ready = themeState as? AppThemeState.Ready ?: return@setContent
            val darkTheme = ready.darkMode ?: isSystemInDarkTheme()

            SystemBarIcons(darkTheme)
            MovieAppTheme(darkTheme = darkTheme) {
                StartNavigation()
            }
        }
    }

    /**
     * Skip drawing until the saved dark mode choice is read (a few ms), so the launch screen
     * stays up instead of flashing a frame in the wrong theme.
     */
    private fun holdFirstFrameUntilThemeIsKnown() {
        val content: View = findViewById(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                val ready = themeViewModel.state.value is AppThemeState.Ready
                if (ready) content.viewTreeObserver.removeOnPreDrawListener(this)
                return ready
            }
        })
    }
}

/**
 * Match the status and navigation bar icons to the app theme rather than the system's,
 * so they stay readable when the user forces dark or light mode. Screens can still override
 * this while shown (the movie detail forces light icons over its backdrop).
 */
@Composable
private fun SystemBarIcons(darkTheme: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, darkTheme) {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
        onDispose {}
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

    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey> { MovieDetailPlaceholder() }

    NavDisplay(
        backStack = backStack,
        sceneStrategies = listOf(listDetailStrategy),
        entryProvider = entryProvider {
            val favoriteMoviesViewModel: FavoriteMoviesViewModel = koinViewModel()
            val upcomingViewModel: UpcomingMoviesViewModel = koinViewModel()
            val bestMoviesViewModel: BestMoviesViewModel = koinViewModel()
            val nowPlayingMoviesViewModel: NowPlayingMoviesViewModel = koinViewModel()
            val discoverMoviesViewModel: DiscoverMoviesViewModel = koinViewModel()
            entry<HomeNav.Home> {
                HomeScreen(
                    favoriteMoviesViewModel,
                    upcomingViewModel,
                    bestMoviesViewModel,
                    nowPlayingMoviesViewModel,
                    discoverMoviesViewModel,
                    onNavigate = { backStack.add(it) }
                )
            }
            entry<MovieNav.MovieDetail>(metadata = detailPane()) { item ->
                MovieDetailsScreen(
                    detail = item,
                    onBackClick = popBackStack,
                    onShareClick = {}
                )
            }
            entry<SettingsNav.Settings> {
                SettingsScreen(onBackClick = popBackStack)
            }
            entry<MovieNav.MovieList>(metadata = listPane()) { item ->
                MovieListScreen(
                    movieListViewModel = koinViewModel(),
                    featureName = item.feature,
                    onBackClick = popBackStack,
                    onNavigate = { key ->
                        // In the split, picking another movie swaps the detail instead of stacking it.
                        // Phones keep stacking details exactly as before.
                        if (key is MovieNav.MovieDetail && listDetailStrategy.isWide) {
                            backStack.openMovieDetail(key)
                        } else {
                            backStack.add(key)
                        }
                    }
                )
            }
        },
        onBack = popBackStack
    )
}
