package com.andura.movie.domain.usecases

import androidx.paging.PagingData
import com.andura.models.Movie
import com.andura.movie.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

fun interface FetchMoviesWithPaginationUseCase {
    suspend operator fun invoke(featureName: String): Flow<PagingData<Movie>>
}

@Factory
class FetchMoviesWithPaginationUseCaseImpl(
    private val repository: MovieRepository
): FetchMoviesWithPaginationUseCase {
    override suspend fun invoke(featureName: String): Flow<PagingData<Movie>> {
        return repository.getMoviesPaginated(featureName)
    }
}
