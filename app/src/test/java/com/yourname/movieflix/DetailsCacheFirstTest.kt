package com.yourname.movieflix

import com.yourname.movieflix.data.api.TmdbApi
import com.yourname.movieflix.data.db.MovieDao
import com.yourname.movieflix.data.db.MovieEntity
import com.yourname.movieflix.data.repo.MoviesRepositoryImpl
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DetailsCacheFirstTest {

    @Test
    fun `getMovieDetails returns cached and does not call API`() = runTest {
        val api = mockk<TmdbApi>()
        val dao = mockk<MovieDao>(relaxed = true)

        coEvery { dao.getById(99) } returns MovieEntity(
            id = 99,
            title = "Cached",
            overview = "Cached",
            posterPath = "/p",
            backdropPath = "/b",
            voteAverage = 9.0,
            releaseDate = "2020-01-01",
            cachedAt = 1L
        )

        val repo = MoviesRepositoryImpl(api, dao)
        val movie = repo.getMovieDetails(99)

        assertEquals("Cached", movie?.title)
        coVerify(exactly = 0) { api.getMovieDetails(any()) }
    }
}
