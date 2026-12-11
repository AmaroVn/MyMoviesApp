package com.andura.movie.list.presentation

import androidx.paging.PagingData
import com.andura.models.Movie
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

sealed interface MovieListViewState {
    data object Loading: MovieListViewState
    data class Content(
        val movies: PagingData<Movie> = PagingData.empty()
    ): MovieListViewState
}
