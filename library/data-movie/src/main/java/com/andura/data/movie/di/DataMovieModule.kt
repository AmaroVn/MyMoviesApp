package com.andura.data.movie.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.andura.data.movie.api.MovieAPI
import com.andura.data.movie.local.FavoriteMovieDao
import com.andura.data.movie.local.MovieDatabase
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import retrofit2.Retrofit

@Module
@ComponentScan("com.andura.data.movie")
class DataMovieModule {
    @Factory
    internal fun provideAMovieApi(retrofit: Retrofit): MovieAPI {
        return retrofit.create(MovieAPI::class.java)
    }

    @Single
    internal fun provideMovieDatabase(context: Context): MovieDatabase =
        Room.databaseBuilder<MovieDatabase>(context, "movies.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Factory
    internal fun provideFavoriteMovieDao(database: MovieDatabase): FavoriteMovieDao =
        database.favoriteMovieDao()
}
