package com.yourname.movieflix.domain.repo

import com.yourname.movieflix.domain.model.Comment
import kotlinx.coroutines.flow.Flow

interface CommentsRepository {
    fun observeComments(movieId: Int): Flow<List<Comment>>
    suspend fun sendComment(movieId: Int, text: String)
}
