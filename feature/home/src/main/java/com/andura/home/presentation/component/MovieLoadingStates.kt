package com.andura.home.presentation.component

import androidx.compose.runtime.Composable
import com.andura.models.Movie
import com.andura.models.mock
import kotlinx.collections.immutable.toImmutableList

@Composable
fun UpcomingLoadingState() {
    val mock = Movie.mock()
    val mockedList = List(5) { mock }
    UpcomingMoviesSection(
        movies = mockedList.toImmutableList(),
        onSeeAllClick = {},
        onMovieClick = {},
        onSaveMovieClick = {},
        isLoading = true,
    )
}

@Composable
fun MovieLoadingState(title: String) {
    val mock = Movie.mock()
    val mockedList = List(5) { mock }
    MoviesSection(
        title = title,
        movies = mockedList.toImmutableList(),
        onSeeAllClick = {},
        onMovieClick = {},
        isLoading = true,
    )
}
