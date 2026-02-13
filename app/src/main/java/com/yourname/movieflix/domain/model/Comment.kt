package com.yourname.movieflix.domain.model

data class Comment(
    val id: String = "",
    val movieId: Int = 0,
    val userId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)
