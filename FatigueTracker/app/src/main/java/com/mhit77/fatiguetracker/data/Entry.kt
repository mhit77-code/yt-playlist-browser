package com.mhit77.fatiguetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single day's VAS (Visual Analogue Scale) record.
 *
 * [morning] and [evening] are stored as 0-100 (mm on a 100mm paper VAS ruler);
 * the UI displays them as 0.0-10.0cm.
 */
@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey val date: String,
    val morning: Int? = null,
    val off: String? = null,
    val evening: Int? = null,
    val note: String? = null
)
