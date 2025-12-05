package com.example.practice1.data

import kotlinx.coroutines.delay
import javax.inject.Inject

class MockApiService @Inject constructor() {
    suspend fun getUsers(): List<UserEntity> {
        delay(1000)
        return listOf(
            UserEntity(1, "John Doe", "johndoe", "john@example.com", "Android Developer", 3),
            UserEntity(2, "Jane Smith", "janesmith", "jane@example.com", "Kotlin Enthusiast", 8)
        )
    }

    fun getPosts(): List<Post> {
        return listOf(
            Post(
                id = 1,
                username = "Jane Smith",
                content = "Just added Hilt to my project! 🗡️",
                likes = 12,
                isLiked = false,
                comments = listOf("Great work!", "Looks amazing!")
            ),
            Post(
                id = 2,
                username = "Bob",
                content = "Why is Dependency Injection so cool?",
                likes = 5,
                isLiked = false,
                comments = emptyList()
            ),
            Post(
                id = 3,
                username = "Alice",
                content = "Can someone help me with Room DAOs?",
                likes = 2,
                isLiked = false,
                comments = listOf("Check the documentation!")
            )
        )
    }
}