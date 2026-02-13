package com.yourname.movieflix.ui.screen.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.domain.repo.UserMoviesRepository
import com.yourname.movieflix.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val moviesRepo: MoviesRepository,
    private val userRepo: UserMoviesRepository
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    private val _ui = MutableStateFlow(DetailsUiState())
    val ui: StateFlow<DetailsUiState> = _ui

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _ui.update { it.copy(movieState = UiState.Loading) }
            try {
                val movie = moviesRepo.getMovieDetails(movieId)
                if (movie == null) {
                    _ui.update { it.copy(movieState = UiState.Empty) }
                    return@launch
                }
                // user flags (если пользователь не залогинен, это кинет ошибку — тогда просто пропустим)
                val fav = runCatching { userRepo.isFavorite(movieId) }.getOrDefault(false)
                val wat = runCatching { userRepo.isWatched(movieId) }.getOrDefault(false)

                _ui.update {
                    it.copy(
                        movieState = UiState.Success(movie),
                        isFavorite = fav,
                        isWatched = wat
                    )
                }
            } catch (e: Exception) {
                _ui.update { it.copy(movieState = UiState.Error(e.message ?: "Details error")) }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val newVal = runCatching { userRepo.toggleFavorite(movieId) }.getOrNull() ?: return@launch
            _ui.update { it.copy(isFavorite = newVal) }
        }
    }

    fun toggleWatched() {
        viewModelScope.launch {
            val newVal = runCatching { userRepo.toggleWatched(movieId) }.getOrNull() ?: return@launch
            _ui.update { it.copy(isWatched = newVal) }
        }
    }
}
