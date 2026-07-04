package com.mhit77.fatiguetracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhit77.fatiguetracker.data.Entry
import com.mhit77.fatiguetracker.data.EntryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val CHART_DAYS = 14

data class HistoryUiState(
    val entries: List<Entry> = emptyList(),
    val chartEntries: List<Entry> = emptyList(),
    val isLoading: Boolean = true
)

class HistoryViewModel(repository: EntryRepository) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = repository.observeAll()
        .map { list ->
            HistoryUiState(
                entries = list,
                chartEntries = list.take(CHART_DAYS).reversed(),
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState()
        )
}
