package com.universitaskuningan.katalog_gitar.data

class GuitarRepository(private val guitarDao: GuitarDao) {

    suspend fun getAllGuitars(): List<GuitarEntity> {
        return guitarDao.getAllGuitars()
    }

    suspend fun getGuitarById(id: Int): GuitarEntity? {
        return guitarDao.getGuitarById(id)
    }

    suspend fun getGuitarsByCategory(categoryId: Int): List<GuitarEntity> {
        return guitarDao.getGuitarsByCategory(categoryId)
    }

    suspend fun searchGuitars(query: String): List<GuitarEntity> {
        return guitarDao.searchGuitars(query)
    }

    suspend fun insertGuitar(guitar: GuitarEntity) {
        guitarDao.insertGuitar(guitar)
    }

    suspend fun insertGuitars(guitars: List<GuitarEntity>) {
        guitarDao.insertGuitars(guitars)
    }

    suspend fun updateGuitar(guitar: GuitarEntity) {
        guitarDao.updateGuitar(guitar)
    }

    suspend fun deleteGuitar(guitar: GuitarEntity) {
        guitarDao.deleteGuitar(guitar)
    }

    suspend fun getGuitarCount(): Int {
        return guitarDao.getGuitarCount()
    }

    suspend fun getGuitarCountByCategory(categoryId: Int): Int {
        return guitarDao.getGuitarCountByCategory(categoryId)
    }

    suspend fun getRecentGuitars(limit: Int): List<GuitarEntity> {
        return guitarDao.getRecentGuitars(limit)
    }
}
