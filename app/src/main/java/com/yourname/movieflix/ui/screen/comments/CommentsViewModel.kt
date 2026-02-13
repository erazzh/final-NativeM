package com.yourname.movieflix.ui.screen.comments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.movieflix.domain.repo.CommentsRepository
import com.yourname.movieflix.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: CommentsRepository
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    private val _ui = MutableStateFlow(CommentsUiState())
    val ui: StateFlow<CommentsUiState> = _ui

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            repo.observeComments(movieId)
                .catch { e -> _ui.update { it.copy(listState = UiState.Error(e.message ?: "Comments error")) } }
                .collectLatest { list ->
                    _ui.update {
                        it.copy(
                            listState = if (list.isEmpty()) UiState.Empty else UiState.Success(list)
                        )
                    }
                }
        }
    }

    fun onInputChange(v: String) {
        _ui.update { it.copy(input = v, sendError = null) }
    }

    fun send() {
        val text = _ui.value.input
        viewModelScope.launch {
            runCatching { repo.sendComment(movieId, text) }
                .onSuccess {
                    _ui.update { it.copy(input = "", sendError = null) }
                }
                .onFailure { e ->
                    _ui.update { it.copy(sendError = e.message ?: "Send failed") }
                }
        }
    }
}
