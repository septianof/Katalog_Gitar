package com.universitaskuningan.katalog_gitar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.MessageDigest

@Database(entities = [UserEntity::class, CategoryEntity::class, GuitarEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun guitarDao(): GuitarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "katalog_gitar"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed data
                        CoroutineScope(Dispatchers.IO).launch {
                            val database = getDatabase(context)

                            // Seed user owner default
                            database.userDao().insertUser(
                                UserEntity(
                                    username = "owner",
                                    name = "Septiano Ferdiansyah",
                                    password = hashPassword("owner123"),
                                    role = "owner",
                                    avatar = null
                                )
                            )

                            // Seed categories default
                            database.categoryDao().insertCategories(
                                listOf(
                                    CategoryEntity(name = "Gitar Akustik"),
                                    CategoryEntity(name = "Gitar Elektrik"),
                                    CategoryEntity(name = "Gitar Klasik"),
                                    CategoryEntity(name = "Gitar Bass")
                                )
                            )
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun hashPassword(password: String): String {
            val md = MessageDigest.getInstance("SHA-256")
            val bytes = md.digest(password.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
