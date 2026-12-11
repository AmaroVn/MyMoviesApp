package com.andura.movie.list.presentation

import com.andura.models.Movie

sealed interface MovieListAction {
    data class MovieClicked(
        val movie: Movie
    ): MovieListAction
}
