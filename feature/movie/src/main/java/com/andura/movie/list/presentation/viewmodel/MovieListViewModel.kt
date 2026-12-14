package com.andura.movie.list.presentation.viewmodel

import com.andura.designsystem.search.SearchMovieUiModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.andura.models.Movie
import com.andura.movie.domain.usecases.FetchBestsViewMoviesUseCase
import com.andura.movie.domain.usecases.FetchDiscoverMoviesUseCase
import com.andura.movie.domain.usecases.FetchMoviesWithPaginationUseCase
import com.andura.movie.domain.usecases.FetchNowPlayingMoviesUseCase
import com.andura.movie.domain.usecases.FetchUpcomingMoviesUseCase
import com.andura.movie.list.presentation.MovieListEvent
import com.andura.movie.list.presentation.MovieListItem
import com.andura.navigation.keys.movie.FeatureName
import com.andura.navigation.keys.movie.MovieNav
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import kotlin.time.Duration.Companion.milliseconds

@KoinViewModel
class MovieListViewModel(
    private val fetchMoviesWithPaginationUseCase: FetchMoviesWithPaginationUseCase
) : ViewModel() {

    private val _event: MutableSharedFlow<MovieListEvent> = MutableSharedFlow()
    val event: SharedFlow<MovieListEvent> = _event.asSharedFlow()

    private val _featureName = MutableStateFlow<String?>(null)
    private val _reloadTrigger = MutableStateFlow(0)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _pagingQuery = MutableStateFlow("")
    /** The (debounced) query the current [filteredMovies] page data was built for. */
    val pagingQuery: StateFlow<String> = _pagingQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    @OptIn(FlowPreview::class)
    private val debouncedSearchQuery = _searchQuery
        .debounce(300L.milliseconds)
        .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredMovies: Flow<PagingData<MovieListItem>> = combine(
        _featureName,
        debouncedSearchQuery,
        _reloadTrigger
    ) { feature, query, _ ->
        feature to query
    }.flatMapLatest { (feature, query) ->
        _pagingQuery.value = query
        if (feature.isNullOrBlank()) {
            flowOf(PagingData.empty())
        } else {
            fetchMoviesWithPaginationUseCase(feature)
                .map { pagingData ->
                    pagingData.map { movie ->
                        MovieListItem(movie = movie, ui = movie.toSearchMovieUiModel())
                    }.filter { item ->
                        if (query.isBlank()) true else item.ui.title.contains(query, ignoreCase = true)
                    }
                }
        }
    }.cachedIn(viewModelScope)

    fun updateLoadStates(loadStates: CombinedLoadStates) {
        _isRefreshing.value = loadStates.refresh is LoadState.Loading
        _isLoadingMore.value = loadStates.append is LoadState.Loading
    }

    fun loadData(featureName: String) {
        if (_featureName.value != featureName) {
            _featureName.value = featureName
        } else {
            _reloadTrigger.value += 1
        }
    }

    fun onQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun refresh(featureName: String) {
        // Favorites already follow the database live; their load states never change, so a refresh
        // would never be reported as finished and the spinner would stay on.
        if (featureName == FeatureName.FAVORITE_MOVIES.name) return
        if (_isRefreshing.value) return
        _isRefreshing.value = true
        loadData(featureName)
    }

    fun handleMovieClick(item: MovieListItem) {
        emitEvent(
            MovieListEvent.Navigate(
                MovieNav.MovieDetail(
                    title = item.ui.title,
                    rating = "",
                    year = item.ui.releaseDate,
                    duration = "",
                    synopsis = item.ui.description,
                    backdropUrl = item.ui.posterUrl,
                    movie = item.movie,
                )
            )
        )
    }

    private fun emitEvent(event: MovieListEvent) {
        viewModelScope.launch {
            _event.emit(event)
        }
    }

    private fun Movie.toSearchMovieUiModel(): SearchMovieUiModel {
        return SearchMovieUiModel(
            id = this.id ?: 0,
            title = this.title ?: "",
            genre = "",
            description = this.overview ?: "",
            releaseDate = this.releaseDate ?: "",
            posterUrl = this.posterPath ?: ""
        )
    }
}
