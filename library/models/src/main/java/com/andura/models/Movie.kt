package com.andura.models

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val adult: Boolean? = null,
    val backdropPath: String? = null,
    val genreIds: List<Int>? = null,
    val id: Int? = null,
    val originalLanguage: String? = null,
    val originalTitle: String? = null,
    val overview: String? = null,
    val popularity: Double? = null,
    val posterPath: String? = null,
    val releaseDate: String? = null,
    val title: String? = null,
    val video: Boolean? = null,
    val voteAverage: Double? = null,
    val voteCount: Int? = null,
) {
    companion object
}

// TMDB genre ids used by the mock.
private const val MOCK_GENRE_SCIENCE_FICTION = 878
private const val MOCK_GENRE_ACTION = 28
private const val MOCK_GENRE_DRAMA = 18

fun Movie.Companion.mock() =
    Movie(
        adult = false,
        backdropPath = "/pWsD91G2R1Da3AKM3ymr3UoIfRb.jpg",
        genreIds = listOf(MOCK_GENRE_SCIENCE_FICTION, MOCK_GENRE_ACTION, MOCK_GENRE_DRAMA),
        id = 933131,
        originalLanguage = "ko",
        originalTitle = "황야",
        overview = "After a deadly earthquake turns Seoul into a lawless badland, " +
            "a fearless huntsman springs into action to rescue a teenager abducted by a mad doctor.",
        popularity = 1924.206,
        posterPath = "https://image.tmdb.org/t/p/w200/zVMyvNowgbsBAL6O6esWfRpAcOb.jpg",
        releaseDate = "2024-01-26",
        title = "Badland Hunters",
        video = false,
        voteAverage = 6.714,
        voteCount = 409
    )
