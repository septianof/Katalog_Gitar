package com.universitaskuningan.katalog_gitar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

@Database(entities = [UserEntity::class, CategoryEntity::class, GuitarEntity::class], version = 4, exportSchema = false)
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

                            // Seed guitars default (8 guitars)
                            try {
                                val guitar1Path = copyAssetToInternalStorage(context, "seed_images/guitar_1.jpg", "seed_guitar_1.jpg")
                                val guitar2Path = copyAssetToInternalStorage(context, "seed_images/guitar_2.jpg", "seed_guitar_2.jpg")
                                val guitar3Path = copyAssetToInternalStorage(context, "seed_images/guitar_3.jpg", "seed_guitar_3.jpg")
                                val guitar4Path = copyAssetToInternalStorage(context, "seed_images/guitar_4.jpg", "seed_guitar_4.jpg")
                                val guitar5Path = copyAssetToInternalStorage(context, "seed_images/guitar_5.jpg", "seed_guitar_5.jpg")
                                val guitar6Path = copyAssetToInternalStorage(context, "seed_images/guitar_6.jpg", "seed_guitar_6.jpg")
                                val guitar7Path = copyAssetToInternalStorage(context, "seed_images/guitar_7.jpg", "seed_guitar_7.jpg")
                                val guitar8Path = copyAssetToInternalStorage(context, "seed_images/guitar_8.jpg", "seed_guitar_8.jpg")

                                database.guitarDao().insertGuitars(
                                    listOf(
                                        // Gitar Akustik (2)
                                        GuitarEntity(
                                            name = "Yamaha F310",
                                            categoryId = 1,
                                            price = 1500000.0,
                                            description = "Gitar akustik entry-level dengan kualitas suara yang baik dan harga terjangkau. Cocok untuk pemula yang ingin belajar gitar akustik.",
                                            specification = "Top: Spruce, Back & Sides: Meranti, Neck: Nato, Fingerboard: Rosewood",
                                            image = guitar1Path
                                        ),
                                        GuitarEntity(
                                            name = "Takamine GD20-NS",
                                            categoryId = 1,
                                            price = 3200000.0,
                                            description = "Gitar akustik dreadnought dengan tone yang warm dan balanced. Desain klasik dengan finishing natural yang elegan.",
                                            specification = "Top: Solid Spruce, Back & Sides: Mahogany, Neck: Mahogany, Fingerboard: Rosewood",
                                            image = guitar2Path
                                        ),
                                        // Gitar Elektrik (2)
                                        GuitarEntity(
                                            name = "Fender Stratocaster",
                                            categoryId = 2,
                                            price = 8500000.0,
                                            description = "Gitar elektrik legendaris dengan versatile tone. Cocok untuk berbagai genre musik dari blues, rock, hingga pop.",
                                            specification = "Body: Alder, Neck: Maple, Fingerboard: Rosewood, Pickups: 3 Single-Coil",
                                            image = guitar3Path
                                        ),
                                        GuitarEntity(
                                            name = "Gibson Les Paul Standard",
                                            categoryId = 2,
                                            price = 25000000.0,
                                            description = "Gitar elektrik premium dengan sustain yang luar biasa dan tone yang thick. Pilihan favorit gitaris rock dan blues.",
                                            specification = "Body: Mahogany with Maple Top, Neck: Mahogany, Fingerboard: Rosewood, Pickups: 2 Humbucker",
                                            image = guitar4Path
                                        ),
                                        // Gitar Klasik (2)
                                        GuitarEntity(
                                            name = "Yamaha C40",
                                            categoryId = 3,
                                            price = 1200000.0,
                                            description = "Gitar klasik nylon string yang sempurna untuk pemula. Tone yang lembut dan mudah dimainkan dengan harga yang sangat terjangkau.",
                                            specification = "Top: Spruce, Back & Sides: Meranti, Neck: Nato, Fingerboard: Rosewood, Strings: Nylon",
                                            image = guitar5Path
                                        ),
                                        GuitarEntity(
                                            name = "Cordoba C5",
                                            categoryId = 3,
                                            price = 4500000.0,
                                            description = "Gitar klasik handmade dengan kualitas concert-level. Tone yang rich dan resonansi yang excellent untuk performance.",
                                            specification = "Top: Solid Canadian Cedar, Back & Sides: Mahogany, Neck: Mahogany, Fingerboard: Rosewood, Strings: Nylon",
                                            image = guitar6Path
                                        ),
                                        // Gitar Bass (2)
                                        GuitarEntity(
                                            name = "Fender Precision Bass",
                                            categoryId = 4,
                                            price = 7500000.0,
                                            description = "Bass elektrik 4-string dengan tone yang punchy dan deep. Standard bass untuk berbagai genre musik dari rock hingga funk.",
                                            specification = "Body: Alder, Neck: Maple, Fingerboard: Rosewood, Pickups: Split Single-Coil, Strings: 4",
                                            image = guitar7Path
                                        ),
                                        GuitarEntity(
                                            name = "Ibanez SR300E",
                                            categoryId = 4,
                                            price = 4200000.0,
                                            description = "Bass elektrik modern dengan neck yang slim dan fast. Versatile tone dengan active electronics untuk berbagai playing style.",
                                            specification = "Body: Mahogany, Neck: Maple, Fingerboard: Jatoba, Pickups: PowerSpan Dual Coil, Strings: 4",
                                            image = guitar8Path
                                        )
                                    )
                                )
                            } catch (e: Exception) {
                                // Jika copy image gagal (misal file belum ada di assets), skip seed guitars
                                e.printStackTrace()
                            }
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

        /**
         * Helper function untuk copy file dari assets ke internal storage
         * @param context Application context
         * @param assetPath Path file di assets (misal: "seed_images/guitar_1.jpg")
         * @param internalFileName Nama file yang akan disimpan di internal storage
         * @return Absolute path file di internal storage
         */
        private fun copyAssetToInternalStorage(
            context: Context,
            assetPath: String,
            internalFileName: String
        ): String {
            val inputStream = context.assets.open(assetPath)
            val file = File(context.filesDir, internalFileName)
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            return file.absolutePath
        }
    }
}
