package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TribeDao {
    @Query("SELECT * FROM tribes ORDER BY nameAr ASC")
    fun getAllTribes(): Flow<List<Tribe>>

    @Query("SELECT * FROM tribes WHERE id = :id")
    fun getTribeById(id: String): Flow<Tribe?>

    @Query("SELECT * FROM tribes WHERE isBookmarked = 1 ORDER BY nameAr ASC")
    fun getBookmarkedTribes(): Flow<List<Tribe>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tribes: List<Tribe>)

    @Update
    suspend fun updateTribe(tribe: Tribe)
}
