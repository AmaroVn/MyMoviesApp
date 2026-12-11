package com.andura.movie.list.presentation

import com.andura.designsystem.search.SearchMovieUiModel
import com.andura.models.Movie

/** A row of the movie list: what the row shows, plus the movie it opens. */
data class MovieListItem(
    val movie: Movie,
    val ui: SearchMovieUiModel,
)
