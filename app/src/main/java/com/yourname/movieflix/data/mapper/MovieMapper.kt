package com.yourname.movieflix.data.mapper

import com.yourname.movieflix.BuildConfig
import com.yourname.movieflix.data.api.dto.MovieDto
import com.yourname.movieflix.data.db.MovieEntity
import com.yourname.movieflix.domain.model.Movie

private fun posterUrl(path: String?): String? =
    path?.let { "${BuildConfig.TMDB_IMAGE_BASE}w500$it" }

private fun backdropUrl(path: String?): String? =
    path?.let { "${BuildConfig.TMDB_IMAGE_BASE}w780$it" }

fun MovieDto.toEntity(now: Long): MovieEntity =
    MovieEntity(
        id = id,
        title = title.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage ?: 0.0,
        releaseDate = releaseDate,
        cachedAt = now
    )

fun MovieEntity.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        overview = overview,
        posterUrl = posterUrl(posterPath),
        backdropUrl = backdropUrl(backdropPath),
        voteAverage = voteAverage,
        releaseDate = releaseDate
    )

fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title.orEmpty(),
        overview = overview.orEmpty(),
        posterUrl = posterUrl(posterPath),
        backdropUrl = backdropUrl(backdropPath),
        voteAverage = voteAverage ?: 0.0,
        releaseDate = releaseDate
    )
