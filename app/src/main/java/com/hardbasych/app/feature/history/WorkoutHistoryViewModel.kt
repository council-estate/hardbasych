package com.hardbasych.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkoutHistoryUiState(
    val workouts: List<ActiveWorkoutDetails> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class WorkoutHistoryViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val uiState: StateFlow<WorkoutHistoryUiState> = sessionRepository
        .observeCompletedWorkouts()
        .map { list ->
            WorkoutHistoryUiState(
                workouts = list,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorkoutHistoryUiState()
        )

    fun deleteWorkout(sessionId: Long) {
        viewModelScope.launch {
            sessionRepository.discardSession(sessionId)
        }
    }
}
