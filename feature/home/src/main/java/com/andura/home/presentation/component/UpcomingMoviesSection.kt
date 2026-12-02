package com.andura.home.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andura.designsystem.card.UpcomingMovieCard
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.models.Movie
import kotlinx.collections.immutable.ImmutableList

@Composable
fun UpcomingMoviesSection(
    modifier: Modifier = Modifier,
    movies: ImmutableList<Movie>,
    onSeeAllClick: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSaveMovieClick: (Movie) -> Unit,
    isLoading: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Upcoming Movies",
                    fontFamily = MovieAppTheme.typography.label01Style.fontFamily,
                    fontSize = MovieAppTheme.typography.label01Style.fontSize,
                    fontWeight = MovieAppTheme.typography.label01Style.fontWeight,
                    color = MovieAppTheme.colors.text
                )
                Text(
                    text = "evidence",
                    fontSize = MovieAppTheme.typography.label03Style.fontSize,
                    color = MovieAppTheme.colors.text,
                    fontWeight = MovieAppTheme.typography.label03Style.fontWeight
                )
            }

            Text(
                text = "See all",
                fontSize = MovieAppTheme.typography.label02Style.fontSize,
                fontWeight = MovieAppTheme.typography.label02Style.fontWeight,
                color = MovieAppTheme.colors.secondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clickable { onSeeAllClick() }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(
                items = movies
            ) { movie ->
                UpcomingMovieCard(
                    title = movie.title ?: "",
                    genre = "action",
                    imageUrl = movie.posterPath ?: "",
                    onCardClick = { onMovieClick(movie) },
                    onSaveClick = { onSaveMovieClick(movie) },
                    isLoading = isLoading
                )
            }
        }
    }
}

