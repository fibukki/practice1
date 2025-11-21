package com.example.practice1.data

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

data class Post(
    val id: Int,
    val username: String,
    val content: String,
    var likes: Int = 0,
    var isLiked: Boolean = false,
    val comments: MutableList<String> = mutableListOf()
)
data class Story(
    val id: Int,
    val username: String,
    val isMyStory: Boolean = false,
    val color: Color = Color.Gray
)

data class Follower(
    val id: Int,
    val name: String,
    var isFollowing: Boolean = false
)