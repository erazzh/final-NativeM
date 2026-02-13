package com.yourname.movieflix.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repo: MoviesRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(SearchUiState())
    val ui: StateFlow<SearchUiState> = _ui

    private var searchJob: Job? = null

    fun onQueryChange(newValue: String) {
        _ui.update { it.copy(query = newValue) }

        // если пусто — сброс
        if (newValue.trim().isEmpty()) {
            searchJob?.cancel()
            _ui.update { SearchUiState(query = newValue, state = UiState.Empty) }
            return
        }

        // debounce: отменяем предыдущий поиск и ждём
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _ui.update { it.copy(state = UiState.Loading, page = 1, endReached = false) }
            delay(400) // debounce 400ms

            runSearch(reset = true)
        }
    }

    fun loadNextPage() {
        val st = _ui.value
        if (st.query.trim().isEmpty()) return
        if (st.endReached) return
        if (st.state is UiState.Loading) return

        viewModelScope.launch { runSearch(reset = false) }
    }

    fun retry() {
        if (_ui.value.query.trim().isEmpty()) return
        viewModelScope.launch { runSearch(reset = true) }
    }

    private suspend fun runSearch(reset: Boolean) {
        val st = _ui.value
        val q = st.query.trim()
        if (q.isEmpty()) return

        val nextPage = if (reset) 1 else (st.page + 1)
        _ui.update { it.copy(state = UiState.Loading) }

        try {
            val items = repo.searchMovies(q, nextPage)

            val merged = if (reset) items else (dataOf(st) + items)
            val end = items.isEmpty()

            _ui.update {
                it.copy(
                    state = if (merged.isEmpty()) UiState.Empty else UiState.Success(merged),
                    page = nextPage,
                    endReached = end
                )
            }
        } catch (e: Exception) {
            _ui.update { it.copy(state = UiState.Error(e.message ?: "Search error")) }
        }
    }

    private fun dataOf(st: SearchUiState) =
        (st.state as? UiState.Success)?.data ?: emptyList()
}
