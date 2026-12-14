package com.hardbasych.app.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseDetailUiState(
    val exercise: Exercise? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val exerciseId: Long = savedStateHandle.get<Long>("exerciseId") ?: 0L

    val uiState: StateFlow<ExerciseDetailUiState> = exerciseRepository
        .observeExerciseById(exerciseId)
        .map { exercise ->
            ExerciseDetailUiState(
                exercise = exercise,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExerciseDetailUiState()
        )

    fun deleteCustomExercise(onDeleted: () -> Unit) {
        viewModelScope.launch {
            exerciseRepository.deleteCustomExercise(exerciseId)
            onDeleted()
        }
    }
}
