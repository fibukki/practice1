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
            Post(1, "Jane Smith", "Just added Hilt to my project! 🗡️", 12),
            Post(2, "Bob", "Why is Dependency Injection so cool?", 5),
            Post(3, "Alice", "Can someone help me with Room DAOs?", 2)
        )
    }
}