package com.mhit77.fatiguetracker

import android.app.Application
import com.mhit77.fatiguetracker.data.AppDatabase
import com.mhit77.fatiguetracker.data.EntryRepository

class FatigueApplication : Application() {

    private val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { EntryRepository(database.entryDao()) }
}
