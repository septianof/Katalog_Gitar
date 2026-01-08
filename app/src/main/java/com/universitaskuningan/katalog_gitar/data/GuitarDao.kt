package com.universitaskuningan.katalog_gitar.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface GuitarDao {
    @Query("SELECT * FROM guitars ORDER BY id ASC")
    suspend fun getAllGuitars(): List<GuitarEntity>

    @Query("SELECT * FROM guitars WHERE id = :id")
    suspend fun getGuitarById(id: Int): GuitarEntity?

    @Query("SELECT * FROM guitars WHERE categoryId = :categoryId ORDER BY name ASC")
    suspend fun getGuitarsByCategory(categoryId: Int): List<GuitarEntity>

    @Query("SELECT * FROM guitars WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchGuitars(query: String): List<GuitarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuitar(guitar: GuitarEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuitars(guitars: List<GuitarEntity>)

    @Update
    suspend fun updateGuitar(guitar: GuitarEntity)

    @Delete
    suspend fun deleteGuitar(guitar: GuitarEntity)

    @Query("SELECT COUNT(*) FROM guitars")
    suspend fun getGuitarCount(): Int

    @Query("SELECT COUNT(*) FROM guitars WHERE categoryId = :categoryId")
    suspend fun getGuitarCountByCategory(categoryId: Int): Int

    @Query("SELECT * FROM guitars ORDER BY id DESC LIMIT :limit")
    suspend fun getRecentGuitars(limit: Int): List<GuitarEntity>
}
