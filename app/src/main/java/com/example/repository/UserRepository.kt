package com.example.repository

import com.example.data.UserDao
import com.example.models.User

/**
 * Repositori untuk mengabstraksi akses data pengguna dari database lokal.
 */
class UserRepository(private val userDao: UserDao) {
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
}
