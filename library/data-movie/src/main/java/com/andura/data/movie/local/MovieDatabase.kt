package com.andura.data.movie.local

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [FavoriteMovieEntity::class], version = 1, exportSchema = true)
@ColumnTypeConverters(GenreIdsConverter::class)
internal abstract class MovieDatabase : RoomDatabase() {
    abstract fun favoriteMovieDao(): FavoriteMovieDao
}
