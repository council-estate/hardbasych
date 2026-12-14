package com.hardbasych.app.feature.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateExerciseUiState(
    val name: String = "",
    val slangName: String = "",
    val aliasesText: String = "",
    val description: String = "",
    val benefits: String = "",
    val technique: String = "",
    val primaryMuscle: MuscleGroup = MuscleGroup.CHEST,
    val secondaryMuscles: Set<MuscleGroup> = emptySet(),
    val equipment: EquipmentType = EquipmentType.BARBELL,
    val metricType: MetricType = MetricType.WEIGHT_REPS,
    val customUnitName: String = "",
    val nameError: String? = null,
    val customUnitError: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class CreateExerciseViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateExerciseUiState())
    val uiState: StateFlow<CreateExerciseUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onSlangNameChange(value: String) {
        _uiState.update { it.copy(slangName = value) }
    }

    fun onAliasesChange(value: String) {
        _uiState.update { it.copy(aliasesText = value) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onBenefitsChange(value: String) {
        _uiState.update { it.copy(benefits = value) }
    }

    fun onTechniqueChange(value: String) {
        _uiState.update { it.copy(technique = value) }
    }

    fun onPrimaryMuscleSelect(muscle: MuscleGroup) {
        _uiState.update { state ->
            state.copy(
                primaryMuscle = muscle,
                secondaryMuscles = state.secondaryMuscles - muscle
            )
        }
    }

    fun onSecondaryMuscleToggle(muscle: MuscleGroup) {
        _uiState.update { state ->
            if (muscle == state.primaryMuscle) return@update state
            val updated = if (muscle in state.secondaryMuscles) {
                state.secondaryMuscles - muscle
            } else {
                state.secondaryMuscles + muscle
            }
            state.copy(secondaryMuscles = updated)
        }
    }

    fun onEquipmentSelect(equipment: EquipmentType) {
        _uiState.update { it.copy(equipment = equipment) }
    }

    fun onMetricTypeSelect(metricType: MetricType) {
        _uiState.update {
            it.copy(
                metricType = metricType,
                customUnitError = if (metricType != MetricType.CUSTOM) null else it.customUnitError
            )
        }
    }

    fun onCustomUnitNameChange(value: String) {
        _uiState.update { it.copy(customUnitName = value, customUnitError = null) }
    }

    fun saveExercise(onSaved: (Long) -> Unit) {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        val trimmedUnit = current.customUnitName.trim()

        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(nameError = "Введите название упражнения") }
            return
        }
        if (current.metricType == MetricType.CUSTOM && trimmedUnit.isEmpty()) {
            _uiState.update { it.copy(customUnitError = "Укажите единицу измерения") }
            return
        }
        if (current.isSaving) return

        _uiState.update { it.copy(isSaving = true) }

        val parsedAliases = current.aliasesText
            .split(",", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val exercise = Exercise(
            name = trimmedName,
            slangName = current.slangName.trim().ifEmpty { trimmedName },
            aliases = parsedAliases,
            description = current.description.trim(),
            benefits = current.benefits.trim(),
            technique = current.technique.trim(),
            primaryMuscle = current.primaryMuscle,
            secondaryMuscles = current.secondaryMuscles.toList(),
            equipment = current.equipment,
            metricType = current.metricType,
            customUnitName = if (current.metricType == MetricType.CUSTOM) trimmedUnit else null,
            isCustom = true
        )

        viewModelScope.launch {
            val id = exerciseRepository.createCustomExercise(exercise)
            _uiState.update { it.copy(isSaving = false) }
            onSaved(id)
        }
    }
}
