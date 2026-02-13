package com.yourname.movieflix

import app.cash.turbine.test
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.ui.screen.search.SearchViewModel
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelDebounceTest {

    @get:Rule
    val rule = TestDispatchersRule()

    @Test
    fun `debounce triggers only last search`() = runTest {
        val repo = mockk<MoviesRepository>()
        coEvery { repo.searchMovies(any(), any()) } returns listOf(
            Movie(1, "X", "Y", null, null, 7.0, null)
        )

        val vm = SearchViewModel(repo)

        vm.ui.test {
            // initial
            awaitItem()

            vm.onQueryChange("a")
            vm.onQueryChange("av")
            vm.onQueryChange("avat")

            // Проматываем время debounce
            advanceTimeBy(450)
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.searchMovies("avat", 1) }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
