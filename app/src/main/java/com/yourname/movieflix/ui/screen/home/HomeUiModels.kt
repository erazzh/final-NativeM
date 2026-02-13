package com.yourname.movieflix.ui.screen.home

import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState

data class HomeSectionState(
    val title: String,
    val state: UiState<List<Movie>>,
    val page: Int,
    val endReached: Boolean
)

data class HomeUiState(
    val hero: Movie? = null,
    val popular: HomeSectionState = HomeSectionState("Popular", UiState.Loading, 1, false),
    val topRated: HomeSectionState = HomeSectionState("Top Rated", UiState.Loading, 1, false),
    val upcoming: HomeSectionState = HomeSectionState("Upcoming", UiState.Loading, 1, false)
)
