package com.yourname.movieflix

import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import com.yourname.movieflix.ui.screen.home.HomeViewModel
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeHeroTest {

    @get:Rule
    val rule = TestDispatchersRule()

    @Test
    fun `hero is first popular movie`() = runTest {
        val repo = mockk<MoviesRepository>()
        coEvery { repo.getPopular(1) } returns listOf(
            Movie(10, "Hero", "", null, null, 8.0, null)
        )
        coEvery { repo.getTopRated(1) } returns emptyList()
        coEvery { repo.getUpcoming(1) } returns emptyList()
        coEvery { repo.getCachedFallback(any()) } returns emptyList()

        val vm = HomeViewModel(repo)

        advanceUntilIdle()

        assertNotNull(vm.ui.value.hero)
        assertEquals(10, vm.ui.value.hero!!.id)
    }
}
