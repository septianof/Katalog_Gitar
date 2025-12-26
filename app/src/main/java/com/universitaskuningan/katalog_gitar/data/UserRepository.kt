package com.universitaskuningan.katalog_gitar.data

import android.content.Context
import com.universitaskuningan.katalog_gitar.data.AppDatabase.Companion.hashPassword
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(context: Context) {
    private val userDao = AppDatabase.getDatabase(context).userDao()

    suspend fun login(username: String, password: String): UserEntity? {
        return withContext(Dispatchers.IO) {
            val user = userDao.getUserByUsername(username)
            if (user != null && user.password == hashPassword(password)) {
                user
            } else {
                null
            }
        }
    }

    suspend fun getUserCount(): Int = withContext(Dispatchers.IO) {
        userDao.getUserCount()
    }

    suspend fun insertUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }
}
