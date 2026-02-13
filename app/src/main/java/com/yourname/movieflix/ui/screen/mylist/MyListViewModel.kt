package com.yourname.movieflix.ui.screen.mylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.domain.repo.UserMoviesRepository
import com.yourname.movieflix.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyListViewModel @Inject constructor(
    private val moviesRepo: MoviesRepository,
    private val userRepo: UserMoviesRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(MyListUiState())
    val ui: StateFlow<MyListUiState> = _ui

    init {
        load()
    }

    fun selectTab(tab: MyListTab) {
        _ui.update { it.copy(tab = tab, state = UiState.Loading) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _ui.update { it.copy(state = UiState.Loading) }

            try {
                val ids = when (_ui.value.tab) {
                    MyListTab.FAVORITES -> userRepo.getFavoriteIds()
                    MyListTab.WATCHED -> userRepo.getWatchedIds()
                }

                if (ids.isEmpty()) {
                    _ui.update { it.copy(state = UiState.Empty) }
                    return@launch
                }

                // Параллельно подтягиваем детали (и оно кэшируется в Room через repo)
                val movies: List<Movie> = ids.map { id ->
                    async { moviesRepo.getMovieDetails(id) }
                }.awaitAll()
                    .filterNotNull()

                _ui.update {
                    it.copy(state = if (movies.isEmpty()) UiState.Empty else UiState.Success(movies))
                }
            } catch (e: Exception) {
                _ui.update { it.copy(state = UiState.Error(e.message ?: "My List error")) }
            }
        }
    }
}
