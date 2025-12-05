package com.example.practice1.data

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.compose.ui.graphics.Color


@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val bio: String = "Android Learner",
    val followers: Int = 0
)
@Stable
data class Post(
    val id: Int,
    val username: String,
    val content: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val comments: List<String> = emptyList()
)
@Immutable
data class Story(
    val id: Int,
    val username: String,
    val isMyStory: Boolean = false,
    val color: Color = Color.Gray
)
@Stable
data class Follower(
    val id: Int,
    val name: String,
    val isFollowing: Boolean = false,
    val avatarUrl: String? = null // Optional URL for Coil image loading
)