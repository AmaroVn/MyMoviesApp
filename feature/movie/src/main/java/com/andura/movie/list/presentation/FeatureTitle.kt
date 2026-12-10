package com.andura.movie.list.presentation

import androidx.annotation.StringRes
import com.andura.movie.R
import com.andura.navigation.keys.movie.FeatureName

/**
 * Toolbar title for a "See all" list. Matches on [FeatureName] constant names, like
 * `MoviePagingSource`, and falls back to popular movies the same way it does.
 */
@StringRes
fun featureTitleRes(featureName: String): Int = when (featureName) {
    FeatureName.UPCOMING_MOVIES.name -> R.string.movie_list_title_upcoming
    FeatureName.NOW_PLAYING_MOVIES.name -> R.string.movie_list_title_now_playing
    FeatureName.DISCOVER_MOVIES.name -> R.string.movie_list_title_discover
    FeatureName.FAVORITE_MOVIES.name -> R.string.movie_list_title_favorites
    else -> R.string.movie_list_title_popular
}
