package com.example.data

import kotlinx.coroutines.flow.Flow

class TribeRepository(private val tribeDao: TribeDao) {
    val allTribes: Flow<List<Tribe>> = tribeDao.getAllTribes()
    val bookmarkedTribes: Flow<List<Tribe>> = tribeDao.getBookmarkedTribes()

    fun getTribeById(id: String): Flow<Tribe?> = tribeDao.getTribeById(id)

    suspend fun updateTribe(tribe: Tribe) = tribeDao.updateTribe(tribe)

    suspend fun insertAll(tribes: List<Tribe>) = tribeDao.insertAll(tribes)
}
