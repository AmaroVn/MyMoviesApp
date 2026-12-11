package com.andura.data.movie.extensions

import com.andura.data.movie.models.MoviesResponse
import com.andura.models.Movie

internal fun MoviesResponse.toMovieList(
    posterUrl: String = "",
    backdropUrl: String = ""
) =
    results.map {
        Movie(
            adult = it.adult,
            backdropPath = "$backdropUrl${it.backdropPath}",
            genreIds = it.genreIds,
            id = it.id,
            originalLanguage = it.originalLanguage,
            originalTitle = it.originalTitle,
            overview = it.overview,
            popularity = it.popularity,
            posterPath = "$posterUrl${it.posterPath}",
            releaseDate = it.releaseDate,
            title = it.title,
            video = it.video,
            voteAverage = it.voteAverage,
            voteCount = it.voteCount,
        )
    }
