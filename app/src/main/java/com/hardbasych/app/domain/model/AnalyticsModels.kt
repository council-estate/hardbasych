package com.hardbasych.app.domain.model

import java.time.LocalDate

enum class AnalyticsPeriod(val labelRu: String, val daysBack: Long?) {
    MONTH_1("1М", 30L),
    MONTH_3("3М", 90L),
    MONTH_6("6М", 180L),
    YEAR_1("1Г", 365L),
    ALL("Всё", null)
}

data class ChartPoint(
    val timestamp: Long,
    val label: String,
    val value: Float,
    val secondaryValue: Float? = null
)

data class HeatmapDay(
    val date: LocalDate,
    val workoutsCount: Int,
    val completedSetsCount: Int
)

data class MuscleDistributionItem(
    val muscle: MuscleGroup,
    val setsCount: Int,
    val share: Float
)

data class LoggedExerciseSummary(
    val exercise: Exercise,
    val sessionsCount: Int,
    val lastPerformedAt: Long,
    val bestValueLabel: String
)

data class AnalyticsOverview(
    val totalWorkouts: Int = 0,
    val totalCompletedSets: Int = 0,
    val totalTonnageKg: Float = 0f,
    val heatmapDays: List<HeatmapDay> = emptyList(),
    val muscleDistribution: List<MuscleDistributionItem> = emptyList(),
    val loggedExercises: List<LoggedExerciseSummary> = emptyList()
)

data class ExerciseSessionPoint(
    val sessionId: Long,
    val sessionName: String,
    val timestamp: Long,
    val maxWeight: Float = 0f,
    val bestEstimated1Rm: Float = 0f,
    val totalTonnage: Float = 0f,
    val maxReps: Int = 0,
    val totalReps: Int = 0,
    val maxDurationSec: Int = 0,
    val totalDurationSec: Int = 0,
    val totalDistance: Float = 0f,
    val totalLaps: Int = 0,
    val maxCustomValue: Float = 0f,
    val totalCustomValue: Float = 0f,
    val completedSetsCount: Int = 0
)

data class WeightRepsPoint(
    val reps: Int,
    val maxWeightKg: Float
)

data class ExerciseAnalyticsData(
    val exercise: Exercise,
    val points: List<ExerciseSessionPoint> = emptyList(),
    val weightByReps: List<WeightRepsPoint> = emptyList()
)
