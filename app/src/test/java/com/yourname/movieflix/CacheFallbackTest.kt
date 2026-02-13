package com.yourname.movieflix

import com.yourname.movieflix.data.api.TmdbApi
import com.yourname.movieflix.data.db.MovieDao
import com.yourname.movieflix.data.db.MovieEntity
import com.yourname.movieflix.data.repo.MoviesRepositoryImpl
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CacheFallbackTest {

    @Test
    fun `getCachedFallback maps entities to domain`() = runTest {
        val api = mockk<TmdbApi>()
        val dao = mockk<MovieDao>()

        coEvery { dao.latest(60) } returns listOf(
            MovieEntity(1, "T", "O", "/p", "/b", 7.0, null, 1L)
        )

        val repo = MoviesRepositoryImpl(api, dao)
        val list = repo.getCachedFallback()

        assertEquals(1, list.size)
        assertEquals("T", list[0].title)
    }
}
