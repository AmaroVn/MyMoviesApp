package com.andura.data.movie.local

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** A favorite movie. Holds every [com.andura.models.Movie] field so a favorites list can show it later. */
@Entity(tableName = "favorite_movies")
internal data class FavoriteMovieEntity(
    @PrimaryKey val id: Int,
    val adult: Boolean?,
    val backdropPath: String?,
    val genreIds: List<Int>?,
    val originalLanguage: String?,
    val originalTitle: String?,
    val overview: String?,
    val popularity: Double?,
    val posterPath: String?,
    val releaseDate: String?,
    val title: String?,
    val video: Boolean?,
    val voteAverage: Double?,
    val voteCount: Int?,
    /** When it was saved (epoch ms); orders the list. Rows from before this column read 0. */
    @ColumnInfo(defaultValue = "0") val savedAt: Long,
)
