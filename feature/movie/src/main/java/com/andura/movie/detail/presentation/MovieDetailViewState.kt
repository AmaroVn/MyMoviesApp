package com.andura.movie.detail.presentation

/** [isFavorite] is null while loading or when the movie can't be saved (no id): the heart is hidden. */
data class MovieDetailViewState(
    val isFavorite: Boolean? = null,
)
