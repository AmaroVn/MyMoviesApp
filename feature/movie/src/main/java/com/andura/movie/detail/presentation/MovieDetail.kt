package com.andura.movie.detail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.andura.designsystem.adaptive.LocalInDetailPane
import com.andura.designsystem.theme.AccentPink
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.designsystem.toolbar.MovieCircleIconButton
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.andura.models.Movie
import com.andura.movie.detail.presentation.viewmodel.MovieDetailViewModel
import com.andura.navigation.keys.movie.MovieNav
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.andura.models.mock
import android.app.Activity
import android.content.res.Configuration
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Detail screen for a navigation entry: the heart is backed by [MovieDetailViewModel]. */
@Composable
fun MovieDetailsScreen(
    detail: MovieNav.MovieDetail,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Keyed per movie: ViewModels here live as long as the activity, and the tablet split swaps movies in place.
    viewModel: MovieDetailViewModel = koinViewModel(
        key = "movie-detail-${detail.movie.id}",
        parameters = { parametersOf(detail.movie) }
    ),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    MovieDetailsScreen(
        title = detail.title,
        rating = detail.rating,
        year = detail.year,
        duration = detail.duration,
        synopsis = detail.synopsis,
        backdropUrl = detail.backdropUrl,
        isFavorite = state.isFavorite,
        onFavoriteClick = { viewModel.dispatchAction(MovieDetailViewAction.FavoriteClicked) },
        onBackClick = onBackClick,
        onShareClick = onShareClick,
        modifier = modifier
    )
}

/** @param isFavorite null hides the heart (still loading, or the movie can't be saved). */
@Composable
fun MovieDetailsScreen(
    title: String,
    rating: String,
    year: String,
    duration: String,
    synopsis: String,
    backdropUrl: String,
    isFavorite: Boolean?,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val inPane = LocalInDetailPane.current
    val colors = MovieAppTheme.colors
    // Status bar icon color is window-wide: only force light icons when the detail owns the whole window.
    if (!inPane) LightStatusBarIcons()

    Column(modifier = modifier.fillMaxSize()) {
        if (inPane) {
            // In the split, a surface strip sits under the status bar so theme-colored icons stay readable.
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(MovieAppTheme.colors.surface)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (inPane) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier)
                .background(Color.Black)
        ) {
            // --- 1. Backdrop Hero Image ---
            AsyncImage(
                model = backdropUrl,
                contentDescription = "Backdrop image for $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .align(Alignment.TopCenter)
            )

            // --- 2. Floating Top Action Bar (Back & Share) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                // Share stays on the right when the back button is hidden in the split.
                horizontalArrangement = if (inPane) Arrangement.End else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button: only when the detail fills the screen. In the split the list stays
                // visible, and system back still closes the detail.
                if (!inPane) {
                    MovieCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBackClick
                    )
                }

                // Share Button
                MovieCircleIconButton(
                    icon = Icons.Default.Share,
                    contentDescription = "Share",
                    onClick = onShareClick
                )
            }

            // --- 3. Movie Info Overlay Container ---
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = colors.surface,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 320.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(24.dp)
                ) {
                    // Drag Handle Indicator
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.textSecondary.copy(alpha = 0.4f))
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title and Save Button Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text,
                            modifier = Modifier.weight(1f)
                        )

                        // Favorite (heart) button
                        if (isFavorite != null) {
                            IconButton(
                                onClick = onFavoriteClick,
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(colors.background, CircleShape)
                            ) {
                                val favoriteIcon =
                                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder
                                val favoriteDescription =
                                    if (isFavorite) "Remove from favorites" else "Add to favorites"
                                Icon(
                                    imageVector = favoriteIcon,
                                    contentDescription = favoriteDescription,
                                    tint = if (isFavorite) AccentPink else colors.text,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Metadata Row: Rating, Year, Duration
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rating ",
                            fontSize = 14.sp,
                            color = colors.textSecondary
                        )
                        Text(
                            text = rating,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = colors.text,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "  •  $year  •  $duration",
                            fontSize = 14.sp,
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Synopsis Header
                    Text(
                        text = "Synopsis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.text
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Synopsis Body Text
                    Text(
                        text = synopsis,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = colors.text.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Preview(name = "Movie detail")
@Preview(name = "Movie detail (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UpcomingMovieCardPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) {
        val movie = Movie.mock()
        MovieDetailsScreen(
            title = movie.title ?: "",
            rating = movie.voteAverage.toString(),
            year = movie.releaseDate ?: "",
            duration = "2h 15m",
            synopsis = movie.overview ?: "",
            backdropUrl = movie.backdropPath ?: "",
            isFavorite = true,
            onFavoriteClick = {},
            onBackClick = { /* Navigate back */ },
            onShareClick = { /* Trigger share intent */ }
        )
    }
}

/**
 * The backdrop under the status bar is always dark, so force light status bar icons
 * while this screen is shown and restore the previous appearance when it leaves.
 */
@Composable
private fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)
        val previous = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = previous }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
