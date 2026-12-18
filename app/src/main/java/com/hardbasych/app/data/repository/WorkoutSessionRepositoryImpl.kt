package com.hardbasych.app.data.repository

import androidx.room.withTransaction
import com.hardbasych.app.data.local.HardbasychDatabase
import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.dao.WorkoutSessionDao
import com.hardbasych.app.data.local.dao.WorkoutTemplateDao
import com.hardbasych.app.data.local.entity.ExerciseLogEntity
import com.hardbasych.app.data.local.entity.SetEntryEntity
import com.hardbasych.app.data.local.entity.WorkoutSessionEntity
import com.hardbasych.app.data.mapper.toDomain
import com.hardbasych.app.domain.model.ActiveExerciseLog
import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.domain.model.SetType
import com.hardbasych.app.domain.model.WorkoutSession
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutSessionRepositoryImpl @Inject constructor(
    private val database: HardbasychDatabase,
    private val sessionDao: WorkoutSessionDao,
    private val templateDao: WorkoutTemplateDao,
    private val exerciseDao: ExerciseDao
) : WorkoutSessionRepository {

    override fun observeActiveSession(): Flow<WorkoutSession?> =
        sessionDao.observeActiveSession().map { it?.toDomain() }

    override fun observeCompletedWorkouts(): Flow<List<ActiveWorkoutDetails>> = combine(
        sessionDao.observeCompletedSessions(),
        sessionDao.observeAllLogs(),
        sessionDao.observeAllSets(),
        exerciseDao.observeAll()
    ) { sessions, allLogs, allSets, allExercises ->
        val exerciseMap = allExercises.associateBy { it.id }
        val logsBySession = allLogs.groupBy { it.sessionId }
        val setsByLog = allSets.groupBy { it.exerciseLogId }

        sessions.map { session ->
            val activeLogs = logsBySession[session.id].orEmpty()
                .sortedBy { it.orderIndex }
                .mapNotNull { log ->
                    val exercise = exerciseMap[log.exerciseId]?.toDomain() ?: return@mapNotNull null
                    val logSets = setsByLog[log.id].orEmpty()
                        .sortedBy { it.setNumber }
                        .map { it.toDomain() }
                    ActiveExerciseLog(
                        id = log.id,
                        sessionId = log.sessionId,
                        exercise = exercise,
                        recordedAt = log.recordedAt,
                        orderIndex = log.orderIndex,
                        supersetGroupId = log.supersetGroupId,
                        sets = logSets
                    )
                }
            ActiveWorkoutDetails(
                session = session.toDomain(),
                exerciseLogs = activeLogs
            )
        }
    }

    override fun observeSessionDetails(sessionId: Long): Flow<ActiveWorkoutDetails?> = combine(
        sessionDao.observeSessionById(sessionId),
        sessionDao.observeLogsForSession(sessionId),
        sessionDao.observeSetsForSession(sessionId),
        exerciseDao.observeAll()
    ) { sessionEntity, logs, sets, exercises ->
        if (sessionEntity == null) return@combine null
        val exerciseMap = exercises.associateBy { it.id }
        val setsByLog = sets.groupBy { it.exerciseLogId }

        val activeLogs = logs.sortedBy { it.orderIndex }.mapNotNull { log ->
            val exercise = exerciseMap[log.exerciseId]?.toDomain() ?: return@mapNotNull null
            val logSets = setsByLog[log.id].orEmpty()
                .sortedBy { it.setNumber }
                .map { it.toDomain() }
            ActiveExerciseLog(
                id = log.id,
                sessionId = log.sessionId,
                exercise = exercise,
                recordedAt = log.recordedAt,
                orderIndex = log.orderIndex,
                supersetGroupId = log.supersetGroupId,
                sets = logSets
            )
        }

        ActiveWorkoutDetails(
            session = sessionEntity.toDomain(),
            exerciseLogs = activeLogs
        )
    }

    override suspend fun startWorkoutFromTemplate(templateId: Long): Long = database.withTransaction {
        val template = templateDao.getById(templateId)
        val templateExercises = templateDao.getTemplateExercises(templateId)
        val now = System.currentTimeMillis()

        val sessionId = sessionDao.insertSession(
            WorkoutSessionEntity(
                templateId = template?.id,
                name = template?.name ?: "Тренировка",
                startedAt = now,
                finishedAt = null,
                notes = template?.notes.orEmpty()
            )
        )
        sessionDao.deleteOtherUnfinishedSessions(sessionId)

        templateExercises.sortedBy { it.orderIndex }.forEachIndexed { index, item ->
            val logId = sessionDao.insertExerciseLog(
                ExerciseLogEntity(
                    sessionId = sessionId,
                    exerciseId = item.exerciseId,
                    recordedAt = now,
                    orderIndex = index,
                    supersetGroupId = null
                )
            )
            val setsCount = item.defaultSetsCount.coerceIn(1, 20)
            val initialSets = (1..setsCount).map { setNum ->
                SetEntryEntity(
                    exerciseLogId = logId,
                    setNumber = setNum,
                    setType = SetType.NORMAL,
                    isCompleted = false
                )
            }
            sessionDao.insertSetEntries(initialSets)
        }

        sessionId
    }

    override suspend fun startEmptyWorkout(name: String): Long = database.withTransaction {
        val now = System.currentTimeMillis()
        val sessionId = sessionDao.insertSession(
            WorkoutSessionEntity(
                templateId = null,
                name = name.trim().ifEmpty { "Свободная тренировка" },
                startedAt = now,
                finishedAt = null,
                notes = ""
            )
        )
        sessionDao.deleteOtherUnfinishedSessions(sessionId)
        sessionId
    }

    override suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long): Long =
        database.withTransaction {
            val existingLogs = sessionDao.getLogsForSession(sessionId)
            val nextOrder = (existingLogs.maxOfOrNull { it.orderIndex } ?: -1) + 1
            val now = System.currentTimeMillis()

            val logId = sessionDao.insertExerciseLog(
                ExerciseLogEntity(
                    sessionId = sessionId,
                    exerciseId = exerciseId,
                    recordedAt = now,
                    orderIndex = nextOrder,
                    supersetGroupId = null
                )
            )

            val defaultSets = (1..3).map { setNum ->
                SetEntryEntity(
                    exerciseLogId = logId,
                    setNumber = setNum,
                    setType = SetType.NORMAL,
                    isCompleted = false
                )
            }
            sessionDao.insertSetEntries(defaultSets)
            logId
        }

    override suspend fun removeExerciseFromSession(exerciseLogId: Long) {
        sessionDao.deleteExerciseLogById(exerciseLogId)
    }

    override suspend fun moveExerciseInSession(sessionId: Long, fromIndex: Int, toIndex: Int) {
        database.withTransaction {
            val logs = sessionDao.getLogsForSession(sessionId).sortedBy { it.orderIndex }.toMutableList()
            if (fromIndex !in logs.indices || toIndex !in logs.indices || fromIndex == toIndex) {
                return@withTransaction
            }
            val moved = logs.removeAt(fromIndex)
            logs.add(toIndex, moved)
            logs.forEachIndexed { idx, log ->
                if (log.orderIndex != idx) {
                    sessionDao.updateExerciseLog(log.copy(orderIndex = idx))
                }
            }
        }
    }

    override suspend fun swapExerciseInSession(
        sessionId: Long,
        exerciseLogId: Long,
        newExerciseId: Long
    ) {
        database.withTransaction {
            val logs = sessionDao.getLogsForSession(sessionId)
            val target = logs.firstOrNull { it.id == exerciseLogId } ?: return@withTransaction
            sessionDao.updateExerciseLog(target.copy(exerciseId = newExerciseId))
        }
    }

    override suspend fun addSetCopyPrevious(exerciseLogId: Long) {
        database.withTransaction {
            val currentSets = sessionDao.getSetsForLog(exerciseLogId)
            val last = currentSets.lastOrNull()
            val nextSetNumber = (last?.setNumber ?: 0) + 1

            sessionDao.insertSetEntry(
                SetEntryEntity(
                    exerciseLogId = exerciseLogId,
                    setNumber = nextSetNumber,
                    setType = last?.setType ?: SetType.NORMAL,
                    weight = last?.weight,
                    reps = last?.reps,
                    distance = last?.distance,
                    laps = last?.laps,
                    durationSec = last?.durationSec,
                    isCompleted = false
                )
            )
        }
    }

    override suspend fun updateSetEntry(setEntry: SetEntry) {
        sessionDao.updateSetEntry(setEntry.toEntity())
    }

    override suspend fun deleteSetEntry(setEntryId: Long, exerciseLogId: Long) {
        database.withTransaction {
            sessionDao.deleteSetEntryById(setEntryId)
            val remaining = sessionDao.getSetsForLog(exerciseLogId)
            remaining.forEachIndexed { idx, entity ->
                val expectedNum = idx + 1
                if (entity.setNumber != expectedNum) {
                    sessionDao.updateSetEntry(entity.copy(setNumber = expectedNum))
                }
            }
        }
    }

    override suspend fun getGhostSetsForExercise(
        exerciseId: Long,
        excludeSessionId: Long
    ): List<SetEntry> {
        val prevLog = sessionDao.getPreviousCompletedLogForExercise(
            exerciseId = exerciseId,
            excludeSessionId = excludeSessionId
        ) ?: return emptyList()
        return sessionDao.getSetsForLog(prevLog.id).map { it.toDomain() }
    }

    override suspend fun getExerciseHistoricalSets(
        exerciseId: Long,
        excludeSessionId: Long
    ): List<SetEntry> = sessionDao
        .getAllCompletedSetsForExerciseHistory(exerciseId, excludeSessionId)
        .map { it.toDomain() }

    override suspend fun groupAsSuperset(sessionId: Long, exerciseLogIds: List<Long>) {
        if (exerciseLogIds.size !in 2..3) return
        database.withTransaction {
            val logs = sessionDao.getLogsForSession(sessionId)
            val nextGroupId = (logs.mapNotNull { it.supersetGroupId }.maxOrNull() ?: 0) + 1
            val selectedSet = exerciseLogIds.toSet()

            // Размещаем сгруппированные упражнения рядом на позиции первого выбранного
            val firstIdx = logs.indexOfFirst { it.id in selectedSet }.coerceAtLeast(0)
            val selectedLogs = logs.filter { it.id in selectedSet }
            val otherLogs = logs.filter { it.id !in selectedSet }

            val reordered = buildList {
                val beforeCount = logs.take(firstIdx).count { it.id !in selectedSet }
                addAll(otherLogs.take(beforeCount))
                addAll(selectedLogs.map { it.copy(supersetGroupId = nextGroupId) })
                addAll(otherLogs.drop(beforeCount))
            }

            reordered.forEachIndexed { idx, log ->
                sessionDao.updateExerciseLog(log.copy(orderIndex = idx))
            }
        }
    }

    override suspend fun ungroupSuperset(sessionId: Long, exerciseLogId: Long) {
        database.withTransaction {
            val logs = sessionDao.getLogsForSession(sessionId)
            val target = logs.firstOrNull { it.id == exerciseLogId } ?: return@withTransaction
            val groupId = target.supersetGroupId ?: return@withTransaction

            sessionDao.updateExerciseLog(target.copy(supersetGroupId = null))

            val remainingInGroup = logs.filter { it.supersetGroupId == groupId && it.id != exerciseLogId }
            if (remainingInGroup.size == 1) {
                sessionDao.updateExerciseLog(remainingInGroup.first().copy(supersetGroupId = null))
            }
        }
    }

    override suspend fun updateSessionMeta(sessionId: Long, name: String, notes: String) {
        val existing = sessionDao.getById(sessionId) ?: return
        sessionDao.updateSession(
            existing.copy(
                name = name.trim().ifEmpty { existing.name },
                notes = notes.trim()
            )
        )
    }

    override suspend fun finishSession(
        sessionId: Long,
        notes: String?,
        overrideStartedAt: Long?,
        durationMinutes: Int?
    ) {
        database.withTransaction {
            val existing = sessionDao.getById(sessionId) ?: return@withTransaction
            val now = System.currentTimeMillis()

            val finalStartedAt = overrideStartedAt ?: existing.startedAt
            val finalFinishedAt = if (overrideStartedAt != null && durationMinutes != null && durationMinutes > 0) {
                finalStartedAt + durationMinutes.coerceIn(1, 600) * 60_000L
            } else {
                maxOf(now, finalStartedAt + 60_000L)
            }
            val finalNotes = notes?.trim() ?: existing.notes

            val wasActive = existing.finishedAt == null
            sessionDao.markSessionFinished(
                sessionId = sessionId,
                startedAt = finalStartedAt,
                finishedAt = finalFinishedAt,
                notes = finalNotes
            )
            // Гарантируем, что при завершении активной тренировки не осталось «висящих» дублей
            if (wasActive) {
                sessionDao.deleteOtherUnfinishedSessions(sessionId)
            }

            if (overrideStartedAt != null) {
                val logs = sessionDao.getLogsForSession(sessionId)
                logs.forEach { log ->
                    sessionDao.updateExerciseLog(log.copy(recordedAt = finalStartedAt))
                }
            }

            existing.templateId?.let { templateId ->
                templateDao.updateLastPerformedAt(templateId, finalFinishedAt)
            }
        }
    }

    override suspend fun discardSession(sessionId: Long) {
        database.withTransaction {
            sessionDao.deleteSessionById(sessionId)
            sessionDao.deleteOtherUnfinishedSessions(sessionId)
        }
    }

    private fun WorkoutSessionEntity.toDomain(): WorkoutSession = WorkoutSession(
        id = id,
        templateId = templateId,
        name = name,
        startedAt = startedAt,
        finishedAt = finishedAt,
        notes = notes
    )

    private fun SetEntryEntity.toDomain(): SetEntry = SetEntry(
        id = id,
        exerciseLogId = exerciseLogId,
        setNumber = setNumber,
        setType = setType,
        weight = weight,
        reps = reps,
        distance = distance,
        laps = laps,
        durationSec = durationSec,
        isCompleted = isCompleted
    )

    private fun SetEntry.toEntity(): SetEntryEntity = SetEntryEntity(
        id = id,
        exerciseLogId = exerciseLogId,
        setNumber = setNumber,
        setType = setType,
        weight = weight,
        reps = reps,
        distance = distance,
        laps = laps,
        durationSec = durationSec,
        isCompleted = isCompleted
    )
}
