package com.yourname.movieflix.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: MoviesRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui

    init {
        loadInitial()
    }

    private fun loadInitial() {
        loadPopular(reset = true)
        loadTopRated(reset = true)
        loadUpcoming(reset = true)
    }

    fun loadPopular(reset: Boolean = false) = loadSection(
        section = Section.POPULAR,
        reset = reset
    )

    fun loadTopRated(reset: Boolean = false) = loadSection(
        section = Section.TOP,
        reset = reset
    )

    fun loadUpcoming(reset: Boolean = false) = loadSection(
        section = Section.UPCOMING,
        reset = reset
    )

    private fun loadSection(section: Section, reset: Boolean) {
        viewModelScope.launch {
            val s = current(section)
            if (!reset && (s.endReached || s.state is UiState.Loading)) return@launch

            val nextPage = if (reset) 1 else (s.page + 1)

            setState(section) { it.copy(state = UiState.Loading, page = if (reset) 1 else it.page) }

            try {
                val list = when (section) {
                    Section.POPULAR -> repo.getPopular(nextPage)
                    Section.TOP -> repo.getTopRated(nextPage)
                    Section.UPCOMING -> repo.getUpcoming(nextPage)
                }

                val merged = if (reset) list else (dataOf(s) + list)
                val end = list.isEmpty()

                setState(section) {
                    it.copy(
                        state = if (merged.isEmpty()) UiState.Empty else UiState.Success(merged),
                        page = nextPage,
                        endReached = end
                    )
                }

                // Hero = первый популярный (если есть)
                if (section == Section.POPULAR) {
                    _ui.update { st ->
                        val hero = merged.firstOrNull()
                        if (hero != null) st.copy(hero = hero) else st
                    }
                }
            } catch (e: Exception) {
                // Offline fallback: показываем кэш, если есть
                val cached = repo.getCachedFallback()
                if (cached.isNotEmpty() && section == Section.POPULAR) {
                    setState(section) {
                        it.copy(state = UiState.Success(cached), page = 1, endReached = true)
                    }
                    _ui.update { it.copy(hero = cached.firstOrNull()) }
                } else {
                    setState(section) { it.copy(state = UiState.Error(e.message ?: "Unknown error")) }
                }
            }
        }
    }

    private fun dataOf(s: HomeSectionState): List<com.yourname.movieflix.domain.model.Movie> =
        (s.state as? UiState.Success)?.data ?: emptyList()

    private fun current(section: Section): HomeSectionState =
        when (section) {
            Section.POPULAR -> _ui.value.popular
            Section.TOP -> _ui.value.topRated
            Section.UPCOMING -> _ui.value.upcoming
        }

    private fun setState(section: Section, fn: (HomeSectionState) -> HomeSectionState) {
        _ui.update { st ->
            when (section) {
                Section.POPULAR -> st.copy(popular = fn(st.popular))
                Section.TOP -> st.copy(topRated = fn(st.topRated))
                Section.UPCOMING -> st.copy(upcoming = fn(st.upcoming))
            }
        }
    }

    private enum class Section { POPULAR, TOP, UPCOMING }
}
