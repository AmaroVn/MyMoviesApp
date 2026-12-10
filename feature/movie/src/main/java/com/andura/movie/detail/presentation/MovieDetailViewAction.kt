package com.andura.movie.detail.presentation

sealed interface MovieDetailViewAction {
    data object FavoriteClicked : MovieDetailViewAction
}
