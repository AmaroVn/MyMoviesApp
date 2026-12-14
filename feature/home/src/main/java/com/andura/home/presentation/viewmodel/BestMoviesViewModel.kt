package com.andura.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andura.home.domain.usecases.FetchBestsViewMoviesUseCase
import com.andura.home.presentation.HomeViewEvent
import com.andura.home.presentation.HomeViewState
import com.andura.home.presentation.failed
import com.andura.home.presentation.reloading
import com.andura.network.extension.onError
import com.andura.network.extension.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class BestMoviesViewModel(
    private val fetchBestsViewMoviesUseCase: FetchBestsViewMoviesUseCase
) : ViewModel() {
    private val _viewState: MutableStateFlow<HomeViewState> =
        MutableStateFlow(HomeViewState.Loading)
    private val _event: MutableSharedFlow<HomeViewEvent> = MutableSharedFlow()
    val viewState: StateFlow<HomeViewState> = _viewState.asStateFlow()
    val event: SharedFlow<HomeViewEvent> = _event.asSharedFlow()

    fun loadData() {
        _viewState.value = _viewState.value.reloading()
        viewModelScope.launch {
            fetchBestsViewMoviesUseCase()
                .onSuccess {
                    _viewState.value = HomeViewState.Content(
                        bestMovies = it.toImmutableList()
                    )
                }.onError {
                    _viewState.value = _viewState.value.failed()
                }
        }
    }
}
