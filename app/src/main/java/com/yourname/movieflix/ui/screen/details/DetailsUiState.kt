package com.yourname.movieflix.ui.screen.details

import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState

data class DetailsUiState(
    val movieState: UiState<Movie> = UiState.Loading,
    val isFavorite: Boolean = false,
    val isWatched: Boolean = false
)
