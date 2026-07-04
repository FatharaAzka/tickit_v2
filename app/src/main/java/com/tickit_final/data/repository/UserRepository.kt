package com.tickit_final.data.repository

import com.tickit_final.data.local.dao.UserDao
import com.tickit_final.data.local.entity.User

class UserRepository(
    private val userDao: UserDao
) {

    suspend fun register(user: User) {
        userDao.insert(user)
    }

    suspend fun login(
        email: String,
        password: String
    ): User? {
        return userDao.login(email, password)
    }

    suspend fun isEmailExist(email: String): Boolean {
        return userDao.isEmailExist(email)
    }
}