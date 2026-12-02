package com.andura.data.movie.models

import com.google.gson.annotations.SerializedName

internal data class MovieResponse(
    @SerializedName("adult")
    val adult: Boolean? = null,
    @SerializedName("backdrop_path")
    val backdropPath: String? = null,
    @SerializedName("genre_ids")
    val genreIds: List<Int>? = null,
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("original_language")
    val originalLanguage: String? = null,
    @SerializedName("original_title")
    val originalTitle: String? = null,
    @SerializedName("overview")
    val overview: String? = null,
    @SerializedName("popularity")
    val popularity: Double? = null,
    @SerializedName("poster_path")
    val posterPath: String? = null,
    @SerializedName("release_date")
    val releaseDate: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("video")
    val video: Boolean? = null,
    @SerializedName("vote_average")
    val voteAverage: Double? = null,
    @SerializedName("vote_count")
    val voteCount: Int? = null,
) {
    companion object
}

internal fun MovieResponse.Companion.mock() =
    MovieResponse(
        adult = false,
        backdropPath = "/pWsD91G2R1Da3AKM3ymr3UoIfRb.jpg",
        genreIds = listOf(878, 28, 18),
        id = 933131,
        originalLanguage = "ko",
        originalTitle = "황야",
        overview = "After a deadly earthquake turns Seoul into a lawless badland, a fearless huntsman springs into action to rescue a teenager abducted by a mad doctor.",
        popularity = 1924.206,
        posterPath = "/zVMyvNowgbsBAL6O6esWfRpAcOb.jpg",
        releaseDate = "2024-01-26",
        title = "Badland Hunters",
        video = false,
        voteAverage = 6.714,
        voteCount = 409
    )