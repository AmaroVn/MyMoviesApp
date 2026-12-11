package com.andura.home.presentation

import com.andura.models.Movie

sealed interface HomeViewAction {
    data class MovieClicked(val movie: Movie): HomeViewAction
    object SeeAllMoviesClicked: HomeViewAction
}
