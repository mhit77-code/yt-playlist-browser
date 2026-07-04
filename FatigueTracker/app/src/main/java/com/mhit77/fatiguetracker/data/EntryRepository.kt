package com.mhit77.fatiguetracker.data

import kotlinx.coroutines.flow.Flow

class EntryRepository(private val dao: EntryDao) {

    fun observeAll(): Flow<List<Entry>> = dao.observeAll()

    suspend fun getByDate(date: String): Entry? = dao.getByDate(date)

    suspend fun save(entry: Entry) = dao.upsert(entry)
}
