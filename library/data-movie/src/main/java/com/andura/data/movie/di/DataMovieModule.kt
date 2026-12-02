package com.andura.data.movie.di

import com.andura.data.movie.api.MovieAPI
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Module
import retrofit2.Retrofit

@Module
@ComponentScan("com.andura.data.movie")
class DataMovieModule {
    @Factory
    internal fun provideAMovieApi(retrofit: Retrofit): MovieAPI {
        return retrofit.create(MovieAPI::class.java)
    }
}