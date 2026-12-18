package com.hardbasych.app.domain.repository

import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

interface WorkoutSessionRepository {
    fun observeActiveSession(): Flow<WorkoutSession?>
    fun observeCompletedWorkouts(): Flow<List<ActiveWorkoutDetails>>
    fun observeSessionDetails(sessionId: Long): Flow<ActiveWorkoutDetails?>

    suspend fun startWorkoutFromTemplate(templateId: Long): Long
    suspend fun startEmptyWorkout(name: String = "Свободная тренировка"): Long

    suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long): Long
    suspend fun removeExerciseFromSession(exerciseLogId: Long)
    suspend fun moveExerciseInSession(sessionId: Long, fromIndex: Int, toIndex: Int)
    suspend fun swapExerciseInSession(sessionId: Long, exerciseLogId: Long, newExerciseId: Long)

    suspend fun addSetCopyPrevious(exerciseLogId: Long)
    suspend fun updateSetEntry(setEntry: SetEntry)
    suspend fun deleteSetEntry(setEntryId: Long, exerciseLogId: Long)

    suspend fun getGhostSetsForExercise(exerciseId: Long, excludeSessionId: Long): List<SetEntry>
    suspend fun getExerciseHistoricalSets(exerciseId: Long, excludeSessionId: Long): List<SetEntry>

    suspend fun groupAsSuperset(sessionId: Long, exerciseLogIds: List<Long>)
    suspend fun ungroupSuperset(sessionId: Long, exerciseLogId: Long)

    suspend fun updateSessionMeta(sessionId: Long, name: String, notes: String)
    suspend fun finishSession(
        sessionId: Long,
        notes: String? = null,
        overrideStartedAt: Long? = null,
        durationMinutes: Int? = null
    )
    suspend fun discardSession(sessionId: Long)
}
