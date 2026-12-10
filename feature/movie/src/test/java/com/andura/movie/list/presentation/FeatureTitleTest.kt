package com.andura.movie.list.presentation

import com.andura.movie.R
import com.andura.navigation.keys.movie.FeatureName
import org.junit.Assert.assertEquals
import org.junit.Test

class FeatureTitleTest {

    @Test
    fun mapsEachFeatureToItsTitle() {
        assertEquals(R.string.movie_list_title_upcoming, featureTitleRes(FeatureName.UPCOMING_MOVIES.name))
        assertEquals(R.string.movie_list_title_popular, featureTitleRes(FeatureName.BEST_MOVIES.name))
        assertEquals(R.string.movie_list_title_now_playing, featureTitleRes(FeatureName.NOW_PLAYING_MOVIES.name))
        assertEquals(R.string.movie_list_title_discover, featureTitleRes(FeatureName.DISCOVER_MOVIES.name))
        assertEquals(R.string.movie_list_title_favorites, featureTitleRes(FeatureName.FAVORITE_MOVIES.name))
    }

    @Test
    fun unknownFeatureFallsBackToPopular() {
        assertEquals(R.string.movie_list_title_popular, featureTitleRes("SOMETHING_ELSE"))
        // The enum's lowercase constructor argument is not the routing key.
        assertEquals(R.string.movie_list_title_popular, featureTitleRes("best_movies"))
    }
}
