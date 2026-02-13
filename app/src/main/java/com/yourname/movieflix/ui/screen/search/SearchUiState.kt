package com.yourname.movieflix.ui.screen.search

import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState

data class SearchUiState(
    val query: String = "",
    val state: UiState<List<Movie>> = UiState.Empty,
    val page: Int = 1,
    val endReached: Boolean = false
)
