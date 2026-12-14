package com.hardbasych.app.domain.model

data class WorkoutPool(
    val id: Long = 0L,
    val name: String,
    val colorHex: String,
    val sortOrder: Int = 0
)

data class WorkoutPoolSummary(
    val pool: WorkoutPool,
    val templatesCount: Int,
    val nextRecommendedTemplateName: String?,
    val lastPerformedAt: Long?
)
