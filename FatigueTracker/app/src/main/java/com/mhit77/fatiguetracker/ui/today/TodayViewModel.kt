package com.mhit77.fatiguetracker.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhit77.fatiguetracker.data.Entry
import com.mhit77.fatiguetracker.data.EntryRepository
import com.mhit77.fatiguetracker.ui.util.todayDateString
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

data class TodayUiState(
    val date: String = todayDateString(),
    val morning: Float = 50f,
    val off: String = "",
    val evening: Float = 50f,
    val note: String = "",
    val isLoading: Boolean = true
)

private const val AUTO_SAVE_DELAY_MS = 800L

class TodayViewModel(private val repository: EntryRepository) : ViewModel() {

    private val date = todayDateString()

    private val _uiState = MutableStateFlow(TodayUiState(date = date))
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private val _saveEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saveEvents: SharedFlow<Unit> = _saveEvents.asSharedFlow()

    private var autoSaveJob: Job? = null
    private var draftLoaded = false

    init {
        viewModelScope.launch {
            val existing = repository.getByDate(date)
            _uiState.update {
                it.copy(
                    morning = existing?.morning?.toFloat() ?: 50f,
                    off = existing?.off ?: "",
                    evening = existing?.evening?.toFloat() ?: 50f,
                    note = existing?.note ?: "",
                    isLoading = false
                )
            }
            draftLoaded = true
        }
    }

    fun onMorningChange(value: Float) {
        _uiState.update { it.copy(morning = value) }
        scheduleAutoSave()
    }

    fun onOffChange(value: String) {
        _uiState.update { it.copy(off = value) }
        scheduleAutoSave()
    }

    fun onEveningChange(value: Float) {
        _uiState.update { it.copy(evening = value) }
        scheduleAutoSave()
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
        scheduleAutoSave()
    }

    fun saveNow() {
        autoSaveJob?.cancel()
        viewModelScope.launch {
            persist()
            _saveEvents.emit(Unit)
        }
    }

    private fun scheduleAutoSave() {
        if (!draftLoaded) return
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY_MS)
            persist()
        }
    }

    private suspend fun persist() {
        val state = _uiState.value
        repository.save(
            Entry(
                date = state.date,
                morning = state.morning.roundToInt(),
                off = state.off.ifBlank { null },
                evening = state.evening.roundToInt(),
                note = state.note.ifBlank { null }
            )
        )
    }
}
