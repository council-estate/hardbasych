package com.hardbasych.app.feature.pools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.model.WorkoutPoolSummary
import com.hardbasych.app.domain.model.WorkoutSession
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoolsUiState(
    val pools: List<WorkoutPoolSummary> = emptyList(),
    val activeSession: WorkoutSession? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class PoolsViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val poolRepository: WorkoutPoolRepository,
    private val sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            exerciseRepository.ensureSeeded()
            poolRepository.ensureStarterPoolsSeeded()
        }
    }

    val uiState: StateFlow<PoolsUiState> = combine(
        poolRepository.observePoolSummaries(),
        sessionRepository.observeActiveSession()
    ) { summaries, active ->
        PoolsUiState(
            pools = summaries,
            activeSession = active,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PoolsUiState()
    )

    fun startEmptyWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = sessionRepository.startEmptyWorkout()
            onStarted(sessionId)
        }
    }

    fun createPool(name: String, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            poolRepository.createPool(name = name, colorHex = colorHex)
        }
    }

    fun updatePool(pool: WorkoutPool, newName: String, newColorHex: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            poolRepository.updatePool(
                pool.copy(
                    name = newName.trim(),
                    colorHex = newColorHex
                )
            )
        }
    }

    fun deletePool(poolId: Long) {
        viewModelScope.launch {
            poolRepository.deletePool(poolId)
        }
    }
}
