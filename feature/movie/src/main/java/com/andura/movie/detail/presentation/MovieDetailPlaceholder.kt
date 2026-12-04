package com.andura.movie.detail.presentation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.movie.R

/** Fills the detail pane of the list-detail split while no movie is selected. */
@Composable
fun MovieDetailPlaceholder(modifier: Modifier = Modifier) {
    val colors = MovieAppTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .padding(MovieAppTheme.dimens.spacing16),
        verticalArrangement = Arrangement.spacedBy(MovieAppTheme.dimens.spacing8, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.Movie,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(R.string.movie_detail_placeholder),
            style = MovieAppTheme.typography.bodyText01Style,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "Placeholder", widthDp = 560, heightDp = 400)
@Preview(name = "Placeholder (dark)", widthDp = 560, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieDetailPlaceholderPreview() {
    MovieAppTheme(darkTheme = isSystemInDarkTheme()) { MovieDetailPlaceholder() }
}
