package com.universitaskuningan.katalog_gitar.data

class UserRepository(private val userDao: UserDao) {

    suspend fun getUserByUsername(username: String): UserEntity? {
        return userDao.getUserByUsername(username)
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun getUserCount(): Int {
        return userDao.getUserCount()
    }

    suspend fun login(username: String, password: String): UserEntity? {
        val user = userDao.getUserByUsername(username)
        return if (user != null && user.password == AppDatabase.hashPassword(password)) {
            user
        } else {
            null
        }
    }
}

