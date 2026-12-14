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
) {
    fun displayTitle(slangMode: Boolean): String =
        if (slangMode && slangName.isNotBlank()) slangName else name

    fun subtitleName(slangMode: Boolean): String? {
        if (slangName.isBlank() || slangName.equals(name, ignoreCase = true)) return null
        return if (slangMode) name else "«$slangName»"
    }
}
