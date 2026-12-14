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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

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
    private val restTimerManager: RestTimerManager,
    private val haptics: HapticFeedbackHelper
) : ViewModel() {

    val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val ghostCache = MutableStateFlow<Map<Long, List<SetEntry>>>(emptyMap())
    private val elapsedSec = MutableStateFlow(0L)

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
        restTimerManager.state,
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
            restTimerManager.start()
        } else {
            haptics.tick()
        }

        viewModelScope.launch {
            sessionRepository.updateSetEntry(filled)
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

    fun finishWorkout(notes: String, onFinished: () -> Unit) {
        restTimerManager.skip()
        haptics.confirm()
        viewModelScope.launch {
            sessionRepository.finishSession(sessionId, notes)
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
