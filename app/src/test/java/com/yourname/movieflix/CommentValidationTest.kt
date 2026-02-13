package com.yourname.movieflix

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.yourname.movieflix.data.firebase.CommentsRepositoryImpl
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CommentValidationTest {

    @Test(expected = IllegalArgumentException::class)
    fun `sendComment empty throws`() = runTest {
        val auth = mockk<FirebaseAuth>(relaxed = true)
        val db = mockk<FirebaseDatabase>(relaxed = true)

        val repo = CommentsRepositoryImpl(auth, db)
        repo.sendComment(1, "   ")
    }
}
