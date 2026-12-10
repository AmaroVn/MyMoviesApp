package com.andura.movie.data

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.andura.data.movie.repository.MovieLocalDataSource
import com.andura.data.movie.repository.MovieRemoteDataSource
import com.andura.models.Movie
import com.andura.navigation.keys.movie.FeatureName
import com.andura.network.model.ResponseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MovieRepositoryFavoritesTest {

    private class FakeRemote : MovieRemoteDataSource {
        var pagedCalls = 0
        override suspend fun getNowPlayingMovies(): ResponseResult<List<Movie>> = error("unused")
        override suspend fun getUpcomingMovies(): ResponseResult<List<Movie>> = error("unused")
        override suspend fun getPopularMovies(): ResponseResult<List<Movie>> = error("unused")
        override suspend fun getDiscoverMovies(): ResponseResult<List<Movie>> = error("unused")
        override suspend fun getMoviesPaginated(featureName: String): Flow<PagingData<Movie>> {
            pagedCalls++
            return flowOf(PagingData.from(listOf(Movie(id = 99, title = "Remote"))))
        }
    }

    private class FakeLocal : MovieLocalDataSource {
        val saved = MutableStateFlow(listOf(Movie(id = 2, title = "B"), Movie(id = 1, title = "A")))
        override fun isFavorite(movieId: Int) = saved.map { list -> list.any { it.id == movieId } }
        override suspend fun saveFavorite(movie: Movie) { saved.value = listOf(movie) + saved.value }
        override suspend fun removeFavorite(movieId: Int) { saved.value = saved.value.filterNot { it.id == movieId } }
        override fun favorites(): Flow<List<Movie>> = saved
    }

    private val remote = FakeRemote()
    private val local = FakeLocal()
    private val repository = HomeRepositoryImpl(remote, local)

    @Test
    fun favoritesFeatureReadsSavedMoviesInOrder() = runTest {
        val movies = repository.getMoviesPaginated(FeatureName.FAVORITE_MOVIES.name).first()
        assertEquals(listOf("B", "A"), flowOf(movies).asSnapshot().map { it.title })
        assertEquals(0, remote.pagedCalls)
    }

    @Test
    fun favoritesFeatureFollowsRemovals() = runTest {
        val flow = repository.getMoviesPaginated(FeatureName.FAVORITE_MOVIES.name)
        local.removeFavorite(2)
        val titles = flowOf(flow.first()).asSnapshot().map { it.title }
        assertEquals(listOf("A"), titles)
        assertFalse("B" in titles)
    }

    @Test
    fun otherFeaturesStillUseTmdb() = runTest {
        val movies = repository.getMoviesPaginated(FeatureName.UPCOMING_MOVIES.name).first()
        assertEquals(listOf("Remote"), flowOf(movies).asSnapshot().map { it.title })
        assertEquals(1, remote.pagedCalls)
    }
}
