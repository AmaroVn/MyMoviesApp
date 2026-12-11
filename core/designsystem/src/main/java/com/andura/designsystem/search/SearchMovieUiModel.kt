package com.andura.designsystem.search

data class SearchMovieUiModel(
    val id: Int,
    val title: String,
    val genre: String,
    val releaseDate: String,
    val posterUrl: String,
    val description: String = ""
)
