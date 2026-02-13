package com.yourname.movieflix.ui.screen.mylist

import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState

data class MyListUiState(
    val tab: MyListTab = MyListTab.FAVORITES,
    val state: UiState<List<Movie>> = UiState.Loading
)

enum class MyListTab { FAVORITES, WATCHED }
