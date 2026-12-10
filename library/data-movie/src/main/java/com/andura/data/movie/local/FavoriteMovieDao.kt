package com.andura.data.movie.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface FavoriteMovieDao {
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE id = :id)")
    fun observeIsFavorite(id: Int): Flow<Boolean>

    /** Most recently saved first; same time falls back to title. */
    @Query("SELECT * FROM favorite_movies ORDER BY savedAt DESC, title ASC")
    fun observeAll(): Flow<List<FavoriteMovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: FavoriteMovieEntity)

    @Query("DELETE FROM favorite_movies WHERE id = :id")
    suspend fun delete(id: Int)
}
