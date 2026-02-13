package com.yourname.movieflix.ui.screen.comments

import com.yourname.movieflix.domain.model.Comment
import com.yourname.movieflix.util.UiState

data class CommentsUiState(
    val listState: UiState<List<Comment>> = UiState.Loading,
    val input: String = "",
    val sendError: String? = null
)
