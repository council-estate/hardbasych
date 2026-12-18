package com.hardbasych.app.feature.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.domain.model.SetType
import com.hardbasych.app.domain.model.TemplateExerciseItem
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseRecordBaseline(
    val hasHistory: Boolean = false,
    val maxWeight: Float = 0f,
    val maxReps: Int = 0,
    val max1Rm: Float = 0f
)

data class ActiveWorkoutUiState(
    val details: ActiveWorkoutDetails? = null,
    val ghostSetsByExerciseId: Map<Long, List<SetEntry>> = emptyMap(),
    val prBadgesBySetId: Map<Long, String> = emptyMap(),
    val restTimer: RestTimerState = RestTimerState(),
    val elapsedSec: Long = 0L,
    val isLoading: Boolean = true
) {
    val isEditingHistory: Boolean
        get() = details?.session?.finishedAt != null

    val completedSetsCount: Int
        get() = details?.exerciseLogs?.sumOf { log -> log.sets.count { it.isCompleted } } ?: 0

    val totalSetsCount: Int
        get() = details?.exerciseLogs?.sumOf { it.sets.size } ?: 0
}

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: WorkoutSessionRepository,
    private val poolRepository: WorkoutPoolRepository,
    exerciseRepository: ExerciseRepository,
    private val restTimerManager: RestTimerManager,
    private val haptics: HapticFeedbackHelper
) : ViewModel() {

    val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val ghostCache = MutableStateFlow<Map<Long, List<SetEntry>>>(emptyMap())
    private val recordBaselines = MutableStateFlow<Map<Long, ExerciseRecordBaseline>>(emptyMap())
    private val prBadges = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val elapsedSec = MutableStateFlow(0L)

    private var sessionStartedAt: Long? = null
    private val requestedGhostIds = mutableSetOf<Long>()

    val allExercises: StateFlow<List<Exercise>> = exerciseRepository.observeAllExercises()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val pools: StateFlow<List<WorkoutPool>> = poolRepository.observePoolSummaries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
        .let { summariesFlow ->
            kotlinx.coroutines.flow.MutableStateFlow<List<WorkoutPool>>(emptyList()).also { target ->
                viewModelScope.launch {
                    summariesFlow.collect { list ->
                        target.value = list.map { it.pool }
                    }
                }
            }
        }

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        sessionRepository.observeSessionDetails(sessionId),
        ghostCache,
        prBadges,
        restTimerManager.state,
        elapsedSec
    ) { details, ghosts, prs, timer, elapsed ->
        if (details != null) {
            if (sessionStartedAt == null) {
                sessionStartedAt = details.session.startedAt
            }
            details.exerciseLogs.forEach { log ->
                val exId = log.exercise.id
                if (requestedGhostIds.add(exId)) {
                    loadGhostAndRecords(exId)
                }
            }
        }
        ActiveWorkoutUiState(
            details = details,
            ghostSetsByExerciseId = ghosts,
            prBadgesBySetId = prs,
            restTimer = timer,
            elapsedSec = elapsed,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ActiveWorkoutUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                val started = sessionStartedAt
                if (started != null) {
                    elapsedSec.value = ((System.currentTimeMillis() - started) / 1000L).coerceAtLeast(0L)
                }
                delay(1_000L)
            }
        }
    }

    private fun loadGhostAndRecords(exerciseId: Long) {
        viewModelScope.launch {
            val prevSets = sessionRepository.getGhostSetsForExercise(
                exerciseId = exerciseId,
                excludeSessionId = sessionId
            )
            ghostCache.update { it + (exerciseId to prevSets) }

            val historySets = sessionRepository.getExerciseHistoricalSets(
                exerciseId = exerciseId,
                excludeSessionId = sessionId
            )
            val baseline = if (historySets.isEmpty()) {
                ExerciseRecordBaseline(hasHistory = false)
            } else {
                val bestW = historySets.mapNotNull { it.weight }.maxOrNull() ?: 0f
                val bestR = historySets.mapNotNull { it.reps }.maxOrNull() ?: 0
                val best1Rm = historySets.mapNotNull { set ->
                    val w = set.weight ?: return@mapNotNull null
                    val r = set.reps ?: return@mapNotNull null
                    if (w <= 0f || r <= 0) null else compute1Rm(w, r)
                }.maxOrNull() ?: 0f
                ExerciseRecordBaseline(
                    hasHistory = true,
                    maxWeight = bestW,
                    maxReps = bestR,
                    max1Rm = best1Rm
                )
            }
            recordBaselines.update { it + (exerciseId to baseline) }
        }
    }

    private fun compute1Rm(weight: Float, reps: Int): Float =
        if (reps <= 1) weight else weight * (1f + reps / 30f)

    fun addExercise(exerciseId: Long) {
        viewModelScope.launch {
            sessionRepository.addExerciseToSession(sessionId, exerciseId)
        }
    }

    fun removeExercise(exerciseLogId: Long) {
        viewModelScope.launch {
            sessionRepository.removeExerciseFromSession(exerciseLogId)
        }
    }

    fun moveExercise(fromIndex: Int, toIndex: Int) {
        haptics.tick()
        viewModelScope.launch {
            sessionRepository.moveExerciseInSession(sessionId, fromIndex, toIndex)
        }
    }

    fun swapExercise(exerciseLogId: Long, newExerciseId: Long) {
        haptics.confirm()
        if (requestedGhostIds.add(newExerciseId)) {
            loadGhostAndRecords(newExerciseId)
        }
        viewModelScope.launch {
            sessionRepository.swapExerciseInSession(sessionId, exerciseLogId, newExerciseId)
        }
    }

    fun saveAsTemplate(poolId: Long, templateName: String, onSaved: () -> Unit) {
        val currentDetails = uiState.value.details ?: return
        val name = templateName.trim().ifEmpty { currentDetails.session.name }
        val items = currentDetails.exerciseLogs.mapIndexed { idx, log ->
            TemplateExerciseItem(
                exercise = log.exercise,
                orderIndex = idx,
                defaultSetsCount = log.sets.size.coerceIn(1, 20)
            )
        }
        haptics.confirm()
        viewModelScope.launch {
            poolRepository.saveTemplate(
                poolId = poolId,
                templateId = null,
                name = name,
                notes = currentDetails.session.notes,
                exercises = items
            )
            onSaved()
        }
    }

    fun addSetCopyPrevious(exerciseLogId: Long) {
        haptics.click()
        viewModelScope.launch {
            sessionRepository.addSetCopyPrevious(exerciseLogId)
        }
    }

    fun deleteSet(setEntryId: Long, exerciseLogId: Long) {
        haptics.tick()
        viewModelScope.launch {
            sessionRepository.deleteSetEntry(setEntryId, exerciseLogId)
        }
    }

    fun updateSetValues(updated: SetEntry) {
        viewModelScope.launch {
            sessionRepository.updateSetEntry(updated)
        }
    }

    /**
     * Прогрессивная перегрузка в 1 тап от прошлой тренировки (+2.5 кг или +1 повтор).
     */
    fun applyGhostOverload(
        setEntry: SetEntry,
        ghostHint: SetEntry,
        weightDelta: Float = 0f,
        repsDelta: Int = 0
    ) {
        haptics.click()
        val baseWeight = setEntry.weight ?: ghostHint.weight
        val baseReps = setEntry.reps ?: ghostHint.reps
        val updated = setEntry.copy(
            weight = if (weightDelta != 0f) ((baseWeight ?: 0f) + weightDelta).coerceAtLeast(0f) else baseWeight,
            reps = if (repsDelta != 0) ((baseReps ?: 0) + repsDelta).coerceAtLeast(1) else baseReps
        )
        viewModelScope.launch {
            sessionRepository.updateSetEntry(updated)
        }
    }

    fun cycleSetType(setEntry: SetEntry) {
        haptics.tick()
        val nextType = when (setEntry.setType) {
            SetType.NORMAL -> SetType.WARMUP
            SetType.WARMUP -> SetType.DROP
            SetType.DROP -> SetType.FAILURE
            SetType.FAILURE -> SetType.NORMAL
        }
        viewModelScope.launch {
            sessionRepository.updateSetEntry(setEntry.copy(setType = nextType))
        }
    }

    fun toggleSetCompleted(exerciseId: Long, setEntry: SetEntry, ghostHint: SetEntry?) {
        val nextCompleted = !setEntry.isCompleted
        val filled = if (nextCompleted && ghostHint != null) {
            setEntry.copy(
                weight = setEntry.weight ?: ghostHint.weight,
                reps = setEntry.reps ?: ghostHint.reps,
                distance = setEntry.distance ?: ghostHint.distance,
                laps = setEntry.laps ?: ghostHint.laps,
                durationSec = setEntry.durationSec ?: ghostHint.durationSec,
                isCompleted = true
            )
        } else {
            setEntry.copy(isCompleted = nextCompleted)
        }

        if (nextCompleted) {
            val prLabel = detectPersonalRecord(exerciseId, filled)
            if (prLabel != null) {
                prBadges.update { it + (filled.id to prLabel) }
                haptics.newPr()
            } else {
                haptics.confirm()
            }
            if (!uiState.value.isEditingHistory) {
                restTimerManager.start()
            }
        } else {
            prBadges.update { it - filled.id }
            haptics.tick()
        }

        viewModelScope.launch {
            sessionRepository.updateSetEntry(filled)
        }
    }

    private fun detectPersonalRecord(exerciseId: Long, set: SetEntry): String? {
        val baseline = recordBaselines.value[exerciseId] ?: return null
        if (!baseline.hasHistory) return null

        val w = set.weight ?: 0f
        val r = set.reps ?: 0
        val current1Rm = if (w > 0f && r > 0) compute1Rm(w, r) else 0f

        return when {
            w > 0f && baseline.maxWeight > 0f && w > baseline.maxWeight -> "NEW PR • Вес"
            current1Rm > 0f && baseline.max1Rm > 0f && current1Rm > baseline.max1Rm + 0.25f -> "NEW PR • 1RM"
            r > 0 && baseline.maxReps > 0 && r > baseline.maxReps && w >= baseline.maxWeight * 0.8f -> "NEW PR • Повторы"
            else -> null
        }
    }

    fun adjustRestTimer(deltaSec: Int) {
        haptics.tick()
        restTimerManager.adjust(deltaSec)
    }

    fun skipRestTimer() {
        haptics.tick()
        restTimerManager.skip()
    }

    fun groupAsSuperset(exerciseLogIds: List<Long>) {
        if (exerciseLogIds.size !in 2..3) return
        haptics.confirm()
        viewModelScope.launch {
            sessionRepository.groupAsSuperset(sessionId, exerciseLogIds)
        }
    }

    fun ungroupSuperset(exerciseLogId: Long) {
        haptics.tick()
        viewModelScope.launch {
            sessionRepository.ungroupSuperset(sessionId, exerciseLogId)
        }
    }

    fun finishWorkout(
        notes: String,
        overrideStartedAt: Long? = null,
        durationMinutes: Int? = null,
        onFinished: () -> Unit
    ) {
        restTimerManager.skip()
        haptics.confirm()
        viewModelScope.launch {
            sessionRepository.finishSession(
                sessionId = sessionId,
                notes = notes,
                overrideStartedAt = overrideStartedAt,
                durationMinutes = durationMinutes
            )
            onFinished()
        }
    }

    fun discardWorkout(onDiscarded: () -> Unit) {
        restTimerManager.skip()
        haptics.click()
        viewModelScope.launch {
            sessionRepository.discardSession(sessionId)
            onDiscarded()
        }
    }
}
