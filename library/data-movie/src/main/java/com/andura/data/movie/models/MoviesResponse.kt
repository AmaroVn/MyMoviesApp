package com.andura.data.movie.models

import com.google.gson.annotations.SerializedName

internal data class MoviesResponse(
    @SerializedName("dates")
    val dates: DatesResponse? = null,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("total_pages")
    val totalPages: Int? = null,
    @SerializedName("total_results")
    val totalResults: Int? = null,
    @SerializedName("results")
    val results: List<MovieResponse> = emptyList()
) {
    companion object
}

internal fun MoviesResponse.Companion.mock() =
    MoviesResponse(
        dates = DatesResponse.mock(),
        page = 1,
        totalPages = 1,
        totalResults = 3,
        results = listOf(
            MovieResponse.mock(),
            MovieResponse.mock(),
            MovieResponse.mock()
        )
    )
