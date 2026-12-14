package com.hardbasych.app.domain.model

data class Exercise(
    val id: Long = 0L,
    val name: String,
    val slangName: String,
    val aliases: List<String> = emptyList(),
    val description: String = "",
    val benefits: String = "",
    val technique: String = "",
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: EquipmentType,
    val metricType: MetricType = MetricType.WEIGHT_REPS,
    val customUnitName: String? = null,
    val illustrationRes: String? = null,
    val isCustom: Boolean = false
)
