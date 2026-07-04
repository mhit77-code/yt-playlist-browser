package com.mhit77.fatiguetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mhit77.fatiguetracker.data.EntryRepository
import com.mhit77.fatiguetracker.ui.history.HistoryViewModel
import com.mhit77.fatiguetracker.ui.today.TodayViewModel

class ViewModelFactory(private val repository: EntryRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(TodayViewModel::class.java) ->
            TodayViewModel(repository) as T

        modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
            HistoryViewModel(repository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
