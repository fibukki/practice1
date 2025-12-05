package com.example.practice1.ui

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice1.data.Follower
import com.example.practice1.data.Post
import com.example.practice1.data.Story
import com.example.practice1.data.UserEntity
import com.example.practice1.data.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    var name by mutableStateOf("John Doe")
    var bio by mutableStateOf("Android Developer")
    var followersCount by mutableIntStateOf(120)
    var isLoading by mutableStateOf(false)
    var stories = mutableStateListOf<Story>()
    var followerList = mutableStateListOf(
        Follower(1, "Alice", isFollowing = true),
        Follower(2, "Bob", isFollowing = false),
        Follower(3, "Charlie", isFollowing = true),
        Follower(4, "David", isFollowing = false),
        Follower(5, "Eve", isFollowing = false),
        Follower(6, "Frank", isFollowing = true),
        Follower(7, "Grace", isFollowing = false),
        Follower(8, "Heidi", isFollowing = true)
    )

    val followerStats by derivedStateOf {
        FollowerStats(
            totalFollowers = followerList.size,
            followingCount = followerList.count { it.isFollowing },
            notFollowingCount = followerList.count { !it.isFollowing }
        )
    }

    val totalLikes by derivedStateOf {
        posts.sumOf { it.likes }
    }

    val totalComments by derivedStateOf {
        posts.sumOf { it.comments.size }
    }

    val engagementRate by derivedStateOf {
        if (posts.isEmpty()) 0f
        else (totalLikes + totalComments).toFloat() / posts.size
    }


    var posts = mutableStateListOf<Post>()

    init {
        loadUser()
        loadPosts()
        loadInitialStories()
    }
    private fun loadInitialStories() {
        stories.add(Story(1, "Alice", color = Color(0xFFEF5350)))
        stories.add(Story(2, "Charlie", color = Color(0xFF42A5F5)))
        stories.add(Story(3, "Frank", color = Color(0xFF66BB6A)))
    }

    fun addMyStory() {
        val newStoryId = (stories.maxOfOrNull { it.id } ?: 0) + 1
        val randomColor = Color(Random.nextLong(0xFFFFFFFF))

        stories.add(0, Story(newStoryId, "Me", isMyStory = true, color = randomColor))
    }

    fun toggleFollow(followerId: Int) {
        val index = followerList.indexOfFirst { it.id == followerId }
        if (index != -1) {
            val person = followerList[index]
            val newStatus = !person.isFollowing

            followerList[index] = person.copy(isFollowing = newStatus)

            if (newStatus) followersCount++ else followersCount--
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            val user = repository.getUserFromDb()
            if (user != null) {
                updateLocalState(user)
            } else {
                name = "New User"
                bio = "Welcome to the app"
            }
        }
    }

    private fun loadPosts() {
        posts.clear()
        posts.addAll(repository.getFeedPosts())
    }
    fun createPost(content: String) {
        if (content.isBlank()) return

        val newPostId = (posts.maxOfOrNull { it.id } ?: 0) + 1

        val newPost = Post(
            id = newPostId,
            username = "Me",
            content = content,
            likes = 0,
            isLiked = false,
            comments = emptyList()
        )

        posts.add(0, newPost)
    }
    fun refreshUserData() {
        viewModelScope.launch {
            isLoading = true
            try {
                val users = repository.fetchUserFromApi()
                if (users.isNotEmpty()) {
                    val newUser = users.first()
                    updateLocalState(newUser)
                    repository.insertUserToDb(newUser)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUser(newName: String, newBio: String) {
        val updatedUser = UserEntity(1, newName, "user", "email", newBio, followersCount)
        updateLocalState(updatedUser)
        viewModelScope.launch {
            repository.insertUserToDb(updatedUser)
        }
    }

    private fun updateLocalState(user: UserEntity) {
        name = user.name
        bio = user.bio
        followersCount = user.followers
    }

    fun toggleLike(postId: Int) {
        val index = posts.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = posts[index]
            posts[index] = post.copy(
                isLiked = !post.isLiked,
                likes = if (post.isLiked) post.likes - 1 else post.likes + 1
            )
        }
    }

    fun addComment(postId: Int, comment: String) {
        val index = posts.indexOfFirst { it.id == postId }
        if (index != -1 && comment.isNotBlank()) {
            val post = posts[index]
            posts[index] = post.copy(comments = post.comments + comment)
        }
    }
}

data class FollowerStats(
    val totalFollowers: Int,
    val followingCount: Int,
    val notFollowingCount: Int
)