package com.hardbasych.app.domain.model

data class WorkoutTemplate(
    val id: Long = 0L,
    val poolId: Long,
    val name: String,
    val notes: String = "",
    val lastPerformedAt: Long? = null
)

data class TemplateExerciseItem(
    val id: Long = 0L,
    val templateId: Long = 0L,
    val exercise: Exercise,
    val orderIndex: Int,
    val defaultSetsCount: Int = 3
)

data class WorkoutTemplateDetails(
    val template: WorkoutTemplate,
    val exercises: List<TemplateExerciseItem>
)
