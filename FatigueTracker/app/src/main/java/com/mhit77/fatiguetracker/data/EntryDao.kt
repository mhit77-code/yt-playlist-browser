package com.mhit77.fatiguetracker.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {

    @Query("SELECT * FROM entries WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): Entry?

    @Query("SELECT * FROM entries ORDER BY date DESC")
    fun observeAll(): Flow<List<Entry>>

    @Upsert
    suspend fun upsert(entry: Entry)
}
