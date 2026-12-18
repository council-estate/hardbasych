package com.hardbasych.app.data.repository

import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.dao.WorkoutSessionDao
import com.hardbasych.app.data.local.entity.SetEntryEntity
import com.hardbasych.app.data.mapper.toDomain
import com.hardbasych.app.domain.model.AnalyticsOverview
import com.hardbasych.app.domain.model.AnalyticsPeriod
import com.hardbasych.app.domain.model.ExerciseAnalyticsData
import com.hardbasych.app.domain.model.ExerciseSessionPoint
import com.hardbasych.app.domain.model.HeatmapDay
import com.hardbasych.app.domain.model.LoggedExerciseSummary
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleDistributionItem
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.model.WeightRepsPoint
import com.hardbasych.app.domain.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepositoryImpl @Inject constructor(
    private val sessionDao: WorkoutSessionDao,
    private val exerciseDao: ExerciseDao
) : AnalyticsRepository {

    override fun observeOverview(period: AnalyticsPeriod): Flow<AnalyticsOverview> = combine(
        sessionDao.observeCompletedSessions(),
        sessionDao.observeAllLogs(),
        sessionDao.observeAllSets(),
        exerciseDao.observeAll()
    ) { allSessions, allLogs, allSets, allExercises ->
        val exerciseMap = allExercises.associateBy { it.id }
        val logsBySession = allLogs.groupBy { it.sessionId }
        val setsByLog = allSets.groupBy { it.exerciseLogId }

        val cutoffMillis = period.daysBack?.let { days ->
            System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days)
        }

        val periodSessions = if (cutoffMillis == null) {
            allSessions
        } else {
            allSessions.filter { (it.finishedAt ?: it.startedAt) >= cutoffMillis }
        }
        val periodSessionIds = periodSessions.map { it.id }.toSet()

        // Heatmap always covers the last 16 weeks (ending on the current week's Sunday or today)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val endOfGrid = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val startOfGrid = endOfGrid.minusWeeks(15).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        val sessionsByDate = allSessions.groupBy { session ->
            Instant.ofEpochMilli(session.startedAt).atZone(zone).toLocalDate()
        }

        val heatmapDays = buildList {
            var cursor = startOfGrid
            while (!cursor.isAfter(endOfGrid)) {
                val daySessions = sessionsByDate[cursor].orEmpty()
                val daySets = daySessions.sumOf { s ->
                    logsBySession[s.id].orEmpty().sumOf { log ->
                        setsByLog[log.id].orEmpty().count { it.isCompleted }
                    }
                }
                add(
                    HeatmapDay(
                        date = cursor,
                        workoutsCount = daySessions.size,
                        completedSetsCount = daySets
                    )
                )
                cursor = cursor.plusDays(1)
            }
        }

        // Period totals & muscle distribution
        var totalCompletedSets = 0
        var totalTonnage = 0f
        val muscleSetCounts = mutableMapOf<MuscleGroup, Int>()

        val periodLogs = allLogs.filter { it.sessionId in periodSessionIds }
        periodLogs.forEach { log ->
            val ex = exerciseMap[log.exerciseId] ?: return@forEach
            val logSets = setsByLog[log.id].orEmpty()
            val effectiveSets = logSets.filter { it.isCompleted }.ifEmpty { logSets }
            val completedCount = logSets.count { it.isCompleted }
            totalCompletedSets += completedCount

            if (effectiveSets.isNotEmpty()) {
                muscleSetCounts[ex.primaryMuscle] =
                    (muscleSetCounts[ex.primaryMuscle] ?: 0) + effectiveSets.size
            }

            if (ex.metricType == MetricType.WEIGHT_REPS) {
                effectiveSets.forEach { set ->
                    val w = set.weight ?: 0f
                    val r = set.reps ?: 0
                    totalTonnage += w * r
                }
            }
        }

        val totalMuscleSets = muscleSetCounts.values.sum().coerceAtLeast(1)
        val muscleDistribution = muscleSetCounts.entries
            .sortedByDescending { it.value }
            .map { (muscle, count) ->
                MuscleDistributionItem(
                    muscle = muscle,
                    setsCount = count,
                    share = count.toFloat() / totalMuscleSets.toFloat()
                )
            }

        // Logged exercises summary (across all completed sessions so user can tap any exercise for charts)
        val completedSessionIds = allSessions.map { it.id }.toSet()
        val logsByExercise = allLogs
            .filter { it.sessionId in completedSessionIds }
            .groupBy { it.exerciseId }

        val loggedExercises = logsByExercise.mapNotNull { (exerciseId, logs) ->
            val exEntity = exerciseMap[exerciseId] ?: return@mapNotNull null
            val exercise = exEntity.toDomain()
            val allExerciseSets = logs.flatMap { log ->
                val raw = setsByLog[log.id].orEmpty()
                raw.filter { it.isCompleted }.ifEmpty { raw }
            }
            val lastTs = logs.maxOfOrNull { it.recordedAt } ?: 0L
            LoggedExerciseSummary(
                exercise = exercise,
                sessionsCount = logs.map { it.sessionId }.distinct().size,
                lastPerformedAt = lastTs,
                bestValueLabel = formatBestMetric(exercise.metricType, exercise.customUnitName, allExerciseSets)
            )
        }.sortedByDescending { it.lastPerformedAt }

        AnalyticsOverview(
            totalWorkouts = periodSessions.size,
            totalCompletedSets = totalCompletedSets,
            totalTonnageKg = totalTonnage,
            heatmapDays = heatmapDays,
            muscleDistribution = muscleDistribution,
            loggedExercises = loggedExercises
        )
    }

    override fun observeExerciseAnalytics(
        exerciseId: Long,
        period: AnalyticsPeriod
    ): Flow<ExerciseAnalyticsData?> = combine(
        exerciseDao.observeById(exerciseId),
        sessionDao.observeCompletedSessions(),
        sessionDao.observeAllLogs(),
        sessionDao.observeAllSets()
    ) { exerciseEntity, sessions, allLogs, allSets ->
        if (exerciseEntity == null) return@combine null
        val exercise = exerciseEntity.toDomain()
        val sessionMap = sessions.associateBy { it.id }
        val setsByLog = allSets.groupBy { it.exerciseLogId }

        val cutoffMillis = period.daysBack?.let { days ->
            System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days)
        }

        val matchingLogs = allLogs
            .filter { it.exerciseId == exerciseId && it.sessionId in sessionMap }
            .filter { log ->
                val ts = sessionMap[log.sessionId]?.startedAt ?: log.recordedAt
                cutoffMillis == null || ts >= cutoffMillis
            }
            .sortedBy { sessionMap[it.sessionId]?.startedAt ?: it.recordedAt }

        val points = matchingLogs.mapNotNull { log ->
            val session = sessionMap[log.sessionId] ?: return@mapNotNull null
            val rawSets = setsByLog[log.id].orEmpty()
            val effectiveSets = rawSets.filter { it.isCompleted }.ifEmpty { rawSets }
            if (effectiveSets.isEmpty()) return@mapNotNull null

            val maxWeight = effectiveSets.mapNotNull { it.weight }.maxOrNull() ?: 0f
            val best1Rm = effectiveSets.mapNotNull { set ->
                val w = set.weight ?: return@mapNotNull null
                val r = set.reps ?: return@mapNotNull null
                if (w <= 0f || r <= 0) return@mapNotNull null
                calculateEpley1Rm(w, r)
            }.maxOrNull() ?: 0f
            val tonnage = effectiveSets.sumOf { set ->
                ((set.weight ?: 0f) * (set.reps ?: 0)).toDouble()
            }.toFloat()

            val maxReps = effectiveSets.mapNotNull { it.reps }.maxOrNull() ?: 0
            val totalReps = effectiveSets.sumOf { it.reps ?: 0 }
            val maxDuration = effectiveSets.mapNotNull { it.durationSec }.maxOrNull() ?: 0
            val totalDuration = effectiveSets.sumOf { it.durationSec ?: 0 }
            val totalDistance = effectiveSets.sumOf { (it.distance ?: 0f).toDouble() }.toFloat()
            val totalLaps = effectiveSets.sumOf { it.laps ?: 0 }
            val maxCustom = effectiveSets.mapNotNull { it.weight }.maxOrNull() ?: 0f
            val totalCustom = effectiveSets.sumOf { (it.weight ?: 0f).toDouble() }.toFloat()

            ExerciseSessionPoint(
                sessionId = session.id,
                sessionName = session.name,
                timestamp = session.startedAt,
                maxWeight = maxWeight,
                bestEstimated1Rm = best1Rm,
                totalTonnage = tonnage,
                maxReps = maxReps,
                totalReps = totalReps,
                maxDurationSec = maxDuration,
                totalDurationSec = totalDuration,
                totalDistance = totalDistance,
                totalLaps = totalLaps,
                maxCustomValue = maxCustom,
                totalCustomValue = totalCustom,
                completedSetsCount = rawSets.count { it.isCompleted }.coerceAtLeast(effectiveSets.size)
            )
        }

        val bestWeightByReps = mutableMapOf<Int, Float>()
        matchingLogs.forEach { log ->
            val rawSets = setsByLog[log.id].orEmpty()
            val effectiveSets = rawSets.filter { it.isCompleted }.ifEmpty { rawSets }
            effectiveSets.forEach { set ->
                val w = set.weight ?: return@forEach
                val r = set.reps ?: return@forEach
                if (w > 0f && r > 0) {
                    val currentMax = bestWeightByReps[r] ?: 0f
                    if (w > currentMax) {
                        bestWeightByReps[r] = w
                    }
                }
            }
        }
        val weightByReps = bestWeightByReps.entries
            .sortedBy { it.key }
            .map { (reps, maxW) -> WeightRepsPoint(reps = reps, maxWeightKg = maxW) }

        ExerciseAnalyticsData(
            exercise = exercise,
            points = points,
            weightByReps = weightByReps
        )
    }

    private fun calculateEpley1Rm(weight: Float, reps: Int): Float =
        if (reps <= 1) weight else weight * (1f + reps / 30f)

    private fun formatBestMetric(
        metricType: MetricType,
        customUnitName: String?,
        sets: List<SetEntryEntity>
    ): String {
        if (sets.isEmpty()) return "—"
        return when (metricType) {
            MetricType.WEIGHT_REPS -> {
                val bestW = sets.mapNotNull { it.weight }.maxOrNull() ?: return "—"
                "Макс. ${formatCompactFloat(bestW)} кг"
            }
            MetricType.REPS_ONLY -> {
                val bestR = sets.mapNotNull { it.reps }.maxOrNull() ?: return "—"
                "Макс. $bestR повт."
            }
            MetricType.TIME -> {
                val bestT = sets.mapNotNull { it.durationSec }.maxOrNull() ?: return "—"
                "Макс. ${bestT}с"
            }
            MetricType.DISTANCE_TIME -> {
                val bestD = sets.mapNotNull { it.distance }.maxOrNull() ?: return "—"
                "Макс. ${formatCompactFloat(bestD)} км"
            }
            MetricType.LAPS_TIME -> {
                val bestL = sets.mapNotNull { it.laps }.maxOrNull() ?: return "—"
                "Макс. $bestL кр."
            }
            MetricType.CUSTOM -> {
                val bestV = sets.mapNotNull { it.weight }.maxOrNull() ?: return "—"
                val unit = customUnitName?.takeIf { it.isNotBlank() } ?: ""
                "Макс. ${formatCompactFloat(bestV)} $unit".trim()
            }
        }
    }

    private fun formatCompactFloat(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString() else "%.1f".format(value)
}
