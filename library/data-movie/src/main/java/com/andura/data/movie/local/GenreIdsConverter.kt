package com.andura.data.movie.local

import androidx.room3.ColumnTypeConverter

/** Stores genre ids as comma-separated text, e.g. `[878, 28]` <-> `"878,28"`. */
internal class GenreIdsConverter {
    @ColumnTypeConverter
    fun fromGenreIds(ids: List<Int>?): String? = ids?.joinToString(",")

    @ColumnTypeConverter
    fun toGenreIds(value: String?): List<Int>? = when {
        value == null -> null
        value.isEmpty() -> emptyList()
        else -> value.split(",").map(String::toInt)
    }
}
