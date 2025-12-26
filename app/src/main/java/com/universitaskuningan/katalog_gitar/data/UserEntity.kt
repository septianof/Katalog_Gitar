package com.universitaskuningan.katalog_gitar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val name: String,
    val password: String,
    val role: String,
    val avatar: String?
)
