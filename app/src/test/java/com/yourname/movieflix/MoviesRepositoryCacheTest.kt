package com.yourname.movieflix

import com.yourname.movieflix.data.api.TmdbApi
import com.yourname.movieflix.data.api.dto.MovieDto
import com.yourname.movieflix.data.api.dto.MoviesPageDto
import com.yourname.movieflix.data.db.MovieDao
import com.yourname.movieflix.data.repo.MoviesRepositoryImpl
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MoviesRepositoryCacheTest {

    @Test
    fun `getPopular saves results to Room`() = runTest {
        val api = mockk<TmdbApi>()
        val dao = mockk<MovieDao>(relaxed = true)

        coEvery { api.getPopular(1) } returns MoviesPageDto(
            page = 1,
            results = listOf(
                MovieDto(1, "T", "O", "/p", "/b", 7.0, "2024-01-01")
            ),
            totalPages = 10
        )

        val repo = MoviesRepositoryImpl(api, dao)
        repo.getPopular(1)

        coVerify(exactly = 1) { dao.upsertAll(any()) }
    }
}
