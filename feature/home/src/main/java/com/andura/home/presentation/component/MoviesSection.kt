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
import com.andura.designsystem.card.BestMovieCard
import com.andura.designsystem.theme.MovieAppTheme
import com.andura.models.Movie
import kotlinx.collections.immutable.ImmutableList

@Composable
fun MoviesSection(
    movies: ImmutableList<Movie>,
    onSeeAllClick: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "",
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
                    text = title,
                    fontFamily = MovieAppTheme.typography.label01Style.fontFamily,
                    fontSize = MovieAppTheme.typography.label02Style.fontSize,
                    fontWeight = MovieAppTheme.typography.label02Style.fontWeight,
                    color = MovieAppTheme.colors.text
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
                BestMovieCard(
                    title = movie.title ?: "",
                    imageUrl = movie.posterPath ?: "",
                    onCardClick = { onMovieClick(movie) },
                    isLoading = isLoading,
                    rating = movie.voteAverage.toString()
                )
            }
        }
    }
}

