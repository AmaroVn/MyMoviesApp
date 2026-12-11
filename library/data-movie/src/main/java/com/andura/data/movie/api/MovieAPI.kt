package com.andura.data.movie.api

import com.andura.data.movie.models.MoviesResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

internal interface MovieAPI {
    @GET("movie/now_playing?language=en-US")
    suspend fun getNowPlayingMovies(
        @Query("page") page: Int = 1,
    ): Response<MoviesResponse>

    @GET("movie/upcoming?language=en-US")
    suspend fun getUpcomingMovies(
        @Query("page") page: Int = 1,
    ): Response<MoviesResponse>

    @GET("movie/popular?language=en-US")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
    ): Response<MoviesResponse>

    @GET("discover/movie?language=en-US")
    suspend fun getDiscoverMovies(
        @Query("page") page: Int = 1,
    ): Response<MoviesResponse>
}
