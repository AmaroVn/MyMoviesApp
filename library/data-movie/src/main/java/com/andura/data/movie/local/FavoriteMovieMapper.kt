package com.andura.data.movie.local

import com.andura.models.Movie

internal fun Movie.toEntity(savedAt: Long): FavoriteMovieEntity {
    val movieId = requireNotNull(id) { "A movie without an id can't be saved as a favorite" }
    return FavoriteMovieEntity(
        id = movieId,
        adult = adult,
        backdropPath = backdropPath,
        genreIds = genreIds,
        originalLanguage = originalLanguage,
        originalTitle = originalTitle,
        overview = overview,
        popularity = popularity,
        posterPath = posterPath,
        releaseDate = releaseDate,
        title = title,
        video = video,
        voteAverage = voteAverage,
        voteCount = voteCount,
        savedAt = savedAt,
    )
}

internal fun FavoriteMovieEntity.toMovie() = Movie(
    adult = adult,
    backdropPath = backdropPath,
    genreIds = genreIds,
    id = id,
    originalLanguage = originalLanguage,
    originalTitle = originalTitle,
    overview = overview,
    popularity = popularity,
    posterPath = posterPath,
    releaseDate = releaseDate,
    title = title,
    video = video,
    voteAverage = voteAverage,
    voteCount = voteCount,
)
