package com.hardbasych.app.domain.model

data class WorkoutSession(
    val id: Long = 0L,
    val templateId: Long? = null,
    val name: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val notes: String = ""
)

data class SetEntry(
    val id: Long = 0L,
    val exerciseLogId: Long,
    val setNumber: Int,
    val setType: SetType = SetType.NORMAL,
    val weight: Float? = null,
    val reps: Int? = null,
    val distance: Float? = null,
    val laps: Int? = null,
    val durationSec: Int? = null,
    val isCompleted: Boolean = false
)

data class ActiveExerciseLog(
    val id: Long,
    val sessionId: Long,
    val exercise: Exercise,
    val recordedAt: Long,
    val orderIndex: Int,
    val supersetGroupId: Int? = null,
    val sets: List<SetEntry> = emptyList()
)

data class ActiveWorkoutDetails(
    val session: WorkoutSession,
    val exerciseLogs: List<ActiveExerciseLog>
)
