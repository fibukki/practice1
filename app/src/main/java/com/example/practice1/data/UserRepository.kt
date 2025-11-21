package com.example.practice1.data

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val apiService: MockApiService
) {
    suspend fun getUserFromDb() = userDao.getUser()

    suspend fun insertUserToDb(user: UserEntity) = userDao.insertUser(user)

    suspend fun fetchUserFromApi() = apiService.getUsers()

    fun getFeedPosts() = apiService.getPosts()
}