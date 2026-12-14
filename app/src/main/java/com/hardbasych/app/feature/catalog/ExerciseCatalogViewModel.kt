package com.hardbasych.app.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseCatalogUiState(
    val searchQuery: String = "",
    val selectedMuscle: MuscleGroup? = null,
    val selectedEquipment: EquipmentType? = null,
    val exercises: List<Exercise> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true
) {
    val hasActiveFilters: Boolean
        get() = selectedMuscle != null || selectedEquipment != null || searchQuery.isNotBlank()
}

@HiltViewModel
class ExerciseCatalogViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    private val selectedEquipment = MutableStateFlow<EquipmentType?>(null)

    init {
        viewModelScope.launch {
            exerciseRepository.ensureSeeded()
        }
    }

    val uiState: StateFlow<ExerciseCatalogUiState> = combine(
        exerciseRepository.observeAllExercises(),
        searchQuery,
        selectedMuscle,
        selectedEquipment
    ) { allExercises, query, muscle, equipment ->
        val trimmedQuery = query.trim()
        val filtered = allExercises.filter { exercise ->
            val matchesMuscle = muscle == null ||
                exercise.primaryMuscle == muscle ||
                muscle in exercise.secondaryMuscles

            val matchesEquipment = equipment == null || exercise.equipment == equipment

            val matchesQuery = trimmedQuery.isEmpty() ||
                exercise.name.contains(trimmedQuery, ignoreCase = true) ||
                exercise.slangName.contains(trimmedQuery, ignoreCase = true) ||
                exercise.aliases.any { it.contains(trimmedQuery, ignoreCase = true) }

            matchesMuscle && matchesEquipment && matchesQuery
        }

        ExerciseCatalogUiState(
            searchQuery = query,
            selectedMuscle = muscle,
            selectedEquipment = equipment,
            exercises = filtered,
            totalCount = allExercises.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExerciseCatalogUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onMuscleFilterToggle(muscle: MuscleGroup) {
        selectedMuscle.value = if (selectedMuscle.value == muscle) null else muscle
    }

    fun onEquipmentFilterToggle(equipment: EquipmentType) {
        selectedEquipment.value = if (selectedEquipment.value == equipment) null else equipment
    }

    fun clearFilters() {
        searchQuery.value = ""
        selectedMuscle.value = null
        selectedEquipment.value = null
    }
}
