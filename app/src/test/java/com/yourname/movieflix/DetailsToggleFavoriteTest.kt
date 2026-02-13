package com.yourname.movieflix

import androidx.lifecycle.SavedStateHandle
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.domain.repo.UserMoviesRepository
import com.yourname.movieflix.ui.screen.details.DetailsViewModel
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsToggleFavoriteTest {

    @get:Rule
    val rule = TestDispatchersRule()

    @Test
    fun `toggleFavorite updates isFavorite`() = runTest {
        val moviesRepo = mockk<MoviesRepository>()
        val userRepo = mockk<UserMoviesRepository>()

        coEvery { moviesRepo.getMovieDetails(5) } returns Movie(5, "A", "B", null, null, 7.0, null)
        coEvery { userRepo.isFavorite(5) } returns false
        coEvery { userRepo.isWatched(5) } returns false
        coEvery { userRepo.toggleFavorite(5) } returns true

        val vm = DetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf("movieId" to 5)),
            moviesRepo = moviesRepo,
            userRepo = userRepo
        )

        advanceUntilIdle()
        assertFalse(vm.ui.value.isFavorite)

        vm.toggleFavorite()
        advanceUntilIdle()
        assertTrue(vm.ui.value.isFavorite)
    }
}
