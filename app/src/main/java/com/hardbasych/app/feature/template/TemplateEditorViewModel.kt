package com.hardbasych.app.feature.template

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.TemplateExerciseItem
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TemplateEditorUiState(
    val isEditMode: Boolean = false,
    val name: String = "",
    val notes: String = "",
    val exercises: List<TemplateExerciseItem> = emptyList(),
    val nameError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

@HiltViewModel
class TemplateEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val poolRepository: WorkoutPoolRepository,
    exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val poolId: Long = savedStateHandle.get<Long>("poolId") ?: 0L
    private val templateId: Long = savedStateHandle.get<Long>("templateId") ?: 0L

    private val _uiState = MutableStateFlow(
        TemplateEditorUiState(isEditMode = templateId > 0L)
    )
    val uiState: StateFlow<TemplateEditorUiState> = _uiState.asStateFlow()

    val allExercises: StateFlow<List<Exercise>> = exerciseRepository.observeAllExercises()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        if (templateId > 0L) {
            viewModelScope.launch {
                val details = poolRepository.observeTemplateDetails(templateId).first()
                if (details != null) {
                    _uiState.update {
                        it.copy(
                            name = details.template.name,
                            notes = details.template.notes,
                            exercises = details.exercises,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun addExercise(exercise: Exercise) {
        _uiState.update { state ->
            val updated = state.exercises + TemplateExerciseItem(
                exercise = exercise,
                orderIndex = state.exercises.size,
                defaultSetsCount = 3
            )
            state.copy(exercises = updated)
        }
    }

    fun removeExerciseAt(index: Int) {
        _uiState.update { state ->
            if (index !in state.exercises.indices) return@update state
            val updated = state.exercises.toMutableList().apply { removeAt(index) }
                .mapIndexed { idx, item -> item.copy(orderIndex = idx) }
            state.copy(exercises = updated)
        }
    }

    fun moveExercise(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            if (fromIndex !in state.exercises.indices || toIndex !in state.exercises.indices) {
                return@update state
            }
            val list = state.exercises.toMutableList()
            val moved = list.removeAt(fromIndex)
            list.add(toIndex, moved)
            val reindexed = list.mapIndexed { idx, item -> item.copy(orderIndex = idx) }
            state.copy(exercises = reindexed)
        }
    }

    fun updateSetsCount(index: Int, delta: Int) {
        _uiState.update { state ->
            if (index !in state.exercises.indices) return@update state
            val list = state.exercises.toMutableList()
            val current = list[index]
            val nextSets = (current.defaultSetsCount + delta).coerceIn(1, 20)
            list[index] = current.copy(defaultSetsCount = nextSets)
            state.copy(exercises = list)
        }
    }

    /**
     * Быстрая замена упражнения на аналог той же группы мышц с сохранением позиции и подходов.
     */
    fun swapExerciseAt(index: Int, replacement: Exercise) {
        _uiState.update { state ->
            if (index !in state.exercises.indices) return@update state
            val list = state.exercises.toMutableList()
            val current = list[index]
            list[index] = current.copy(exercise = replacement)
            state.copy(exercises = list)
        }
    }

    fun saveTemplate(onSaved: () -> Unit) {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(nameError = "Введите название тренировки") }
            return
        }
        if (current.isSaving) return

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            poolRepository.saveTemplate(
                poolId = poolId,
                templateId = templateId.takeIf { it > 0L },
                name = trimmedName,
                notes = current.notes.trim(),
                exercises = current.exercises
            )
            _uiState.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}
