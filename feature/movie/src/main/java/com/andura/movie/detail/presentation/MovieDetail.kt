package com.andura.movie.detail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.models.Movie
import com.andura.models.mock
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Design System Colors
private val DarkText = Color(0xFF111111)
private val MutedText = Color(0xFF8E8E93)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val AccentPink = Color(0xFFFF2D55)

@Composable
fun MovieDetailsScreen(
    title: String,
    rating: String,
    year: String,
    duration: String,
    synopsis: String,
    backdropUrl: String,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSaved by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val inPane = LocalInDetailPane.current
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
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(SurfaceWhite, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Share Button
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(SurfaceWhite, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = DarkText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // --- 3. Movie Info Overlay Container ---
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = SurfaceWhite,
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
                            .background(Color(0xFFE0E0E0))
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
                            color = DarkText,
                            modifier = Modifier.weight(1f)
                        )

                        // Save / Bookmark Icon Button
                        IconButton(
                            onClick = { isSaved = !isSaved },
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFFF6F6F8), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isSaved) "Unsave Movie" else "Save Movie",
                                tint = if (isSaved) AccentPink else DarkText,
                                modifier = Modifier.size(22.dp)
                            )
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
                            color = MutedText
                        )
                        Text(
                            text = rating,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = DarkText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "  •  $year  •  $duration",
                            fontSize = 14.sp,
                            color = MutedText
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Synopsis Header
                    Text(
                        text = "Synopsis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Synopsis Body Text
                    Text(
                        text = synopsis,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = DarkText.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Preview
@Composable
fun UpcomingMovieCardPreview() {
    MovieAppTheme {
        val movie = Movie.mock()
        MovieDetailsScreen(
            title = movie.title ?: "",
            rating = movie.voteAverage.toString(),
            year = movie.releaseDate ?: "",
            duration = "2h 15m",
            synopsis = movie.overview ?: "",
            backdropUrl = movie.backdropPath ?: "",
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
