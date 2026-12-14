package com.hardbasych.app.feature.pools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.model.WorkoutPoolSummary
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoolsUiState(
    val pools: List<WorkoutPoolSummary> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class PoolsViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val poolRepository: WorkoutPoolRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            exerciseRepository.ensureSeeded()
            poolRepository.ensureStarterPoolsSeeded()
        }
    }

    val uiState: StateFlow<PoolsUiState> = poolRepository.observePoolSummaries()
        .map { summaries ->
            PoolsUiState(
                pools = summaries,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PoolsUiState()
        )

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
