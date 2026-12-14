package com.hardbasych.app.feature.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.domain.model.SetType
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RestTimerState(
    val isRunning: Boolean = false,
    val remainingSec: Int = 0,
    val totalSec: Int = 90,
    val defaultRestSec: Int = 90
)

data class ActiveWorkoutUiState(
    val details: ActiveWorkoutDetails? = null,
    val ghostSetsByExerciseId: Map<Long, List<SetEntry>> = emptyMap(),
    val restTimer: RestTimerState = RestTimerState(),
    val elapsedSec: Long = 0L,
    val isLoading: Boolean = true
) {
    val completedSetsCount: Int
        get() = details?.exerciseLogs?.sumOf { log -> log.sets.count { it.isCompleted } } ?: 0

    val totalSetsCount: Int
        get() = details?.exerciseLogs?.sumOf { it.sets.size } ?: 0
}

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: WorkoutSessionRepository,
    exerciseRepository: ExerciseRepository,
    private val haptics: HapticFeedbackHelper
) : ViewModel() {

    val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val ghostCache = MutableStateFlow<Map<Long, List<SetEntry>>>(emptyMap())
    private val restTimerState = MutableStateFlow(RestTimerState())
    private val elapsedSec = MutableStateFlow(0L)

    private var restTimerJob: Job? = null
    private var sessionStartedAt: Long? = null
    private val requestedGhostIds = mutableSetOf<Long>()

    val allExercises: StateFlow<List<Exercise>> = exerciseRepository.observeAllExercises()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        sessionRepository.observeSessionDetails(sessionId),
        ghostCache,
        restTimerState,
        elapsedSec
    ) { details, ghosts, timer, elapsed ->
        if (details != null) {
            if (sessionStartedAt == null) {
                sessionStartedAt = details.session.startedAt
            }
            details.exerciseLogs.forEach { log ->
                val exId = log.exercise.id
                if (requestedGhostIds.add(exId)) {
                    loadGhostSets(exId)
                }
            }
        }
        ActiveWorkoutUiState(
            details = details,
            ghostSetsByExerciseId = ghosts,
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

    private fun loadGhostSets(exerciseId: Long) {
        viewModelScope.launch {
            val prevSets = sessionRepository.getGhostSetsForExercise(
                exerciseId = exerciseId,
                excludeSessionId = sessionId
            )
            ghostCache.update { it + (exerciseId to prevSets) }
        }
    }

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

    /**
     * Отмечает подход выполненным.
     * Если поля пустые и есть Ghost Mode подсказка — подставляет прошлые значения в 1 тап.
     * Автоматически запускает умный таймер отдыха.
     */
    fun toggleSetCompleted(setEntry: SetEntry, ghostHint: SetEntry?) {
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
            haptics.confirm()
            startRestTimer()
        } else {
            haptics.tick()
        }

        viewModelScope.launch {
            sessionRepository.updateSetEntry(filled)
        }
    }

    fun startRestTimer(seconds: Int = restTimerState.value.defaultRestSec) {
        val targetSec = seconds.coerceIn(15, 600)
        restTimerJob?.cancel()
        restTimerState.update {
            it.copy(
                isRunning = true,
                remainingSec = targetSec,
                totalSec = targetSec
            )
        }
        restTimerJob = viewModelScope.launch {
            while (restTimerState.value.isRunning && restTimerState.value.remainingSec > 0) {
                delay(1_000L)
                val next = (restTimerState.value.remainingSec - 1).coerceAtLeast(0)
                if (next == 0) {
                    restTimerState.update { it.copy(isRunning = false, remainingSec = 0) }
                    haptics.timerFinished()
                } else {
                    restTimerState.update { it.copy(remainingSec = next) }
                }
            }
        }
    }

    fun adjustRestTimer(deltaSec: Int) {
        haptics.tick()
        restTimerState.update { state ->
            val newRemaining = (state.remainingSec + deltaSec).coerceIn(5, 600)
            val newTotal = maxOf(state.totalSec, newRemaining)
            val newDefault = (state.defaultRestSec + deltaSec).coerceIn(15, 600)
            state.copy(
                remainingSec = newRemaining,
                totalSec = newTotal,
                defaultRestSec = newDefault
            )
        }
    }

    fun skipRestTimer() {
        haptics.tick()
        restTimerJob?.cancel()
        restTimerState.update { it.copy(isRunning = false, remainingSec = 0) }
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

    fun updateSessionNotes(notes: String) {
        val currentName = uiState.value.details?.session?.name ?: return
        viewModelScope.launch {
            sessionRepository.updateSessionMeta(sessionId, currentName, notes)
        }
    }

    fun finishWorkout(onFinished: () -> Unit) {
        restTimerJob?.cancel()
        haptics.confirm()
        viewModelScope.launch {
            sessionRepository.finishSession(sessionId)
            onFinished()
        }
    }

    fun discardWorkout(onDiscarded: () -> Unit) {
        restTimerJob?.cancel()
        haptics.click()
        viewModelScope.launch {
            sessionRepository.discardSession(sessionId)
            onDiscarded()
        }
    }
}
