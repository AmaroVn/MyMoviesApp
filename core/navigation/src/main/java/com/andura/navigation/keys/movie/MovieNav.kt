package com.andura.navigation.keys.movie

import androidx.navigation3.runtime.NavKey
import com.andura.models.Movie
import kotlinx.serialization.Serializable

@Serializable
sealed interface  MovieNav: NavKey {
    @Serializable data class MovieList(
        val feature: String
    ) : MovieNav {
    }
    @Serializable data class MovieDetail(
        val title: String,
        val rating: String,
        val year: String,
        val duration: String,
        val synopsis: String,
        val backdropUrl: String,
        val movie: Movie,
    ) : MovieNav
}

enum class FeatureName(name: String) {
    UPCOMING_MOVIES("upcoming_movies"),
    BEST_MOVIES("best_movies"),
    NOW_PLAYING_MOVIES("now_playing_movies"),
    DISCOVER_MOVIES("discover_movies"),
    FAVORITE_MOVIES("favorite_movies")
}