package com.yourname.movieflix

import app.cash.turbine.test
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.ui.screen.search.SearchViewModel
import com.yourname.movieflix.util.UiState
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class SearchPaginationMergeTest {

    @get:Rule
    val rule = TestDispatchersRule()

    @Test
    fun `loadNextPage merges results`() = runTest {
        val repo = mockk<MoviesRepository>()
        coEvery { repo.searchMovies("bat", 1) } returns listOf(
            Movie(1, "A", "", null, null, 1.0, null)
        )
        coEvery { repo.searchMovies("bat", 2) } returns listOf(
            Movie(2, "B", "", null, null, 1.0, null)
        )

        val vm = SearchViewModel(repo)

        vm.ui.test {
            awaitItem()
            vm.onQueryChange("bat")
            advanceTimeBy(450)
            advanceUntilIdle()

            vm.loadNextPage()
            advanceUntilIdle()

            val st = vm.ui.value.state
            assertTrue(st is UiState.Success)
            val list = (st as UiState.Success).data
            assertEquals(2, list.size)
            assertEquals(listOf(1,2), list.map { it.id })

            cancelAndIgnoreRemainingEvents()
        }
    }
}
