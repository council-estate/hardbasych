package com.hardbasych.app.data.backup

import androidx.room.withTransaction
import com.hardbasych.app.data.local.HardbasychDatabase
import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.dao.WorkoutPoolDao
import com.hardbasych.app.data.local.dao.WorkoutSessionDao
import com.hardbasych.app.data.local.dao.WorkoutTemplateDao
import com.hardbasych.app.data.local.entity.ExerciseEntity
import com.hardbasych.app.data.local.entity.ExerciseLogEntity
import com.hardbasych.app.data.local.entity.SetEntryEntity
import com.hardbasych.app.data.local.entity.TemplateExerciseEntity
import com.hardbasych.app.data.local.entity.WorkoutPoolEntity
import com.hardbasych.app.data.local.entity.WorkoutSessionEntity
import com.hardbasych.app.data.local.entity.WorkoutTemplateEntity
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.model.SetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class BackupStats(
    val exercisesCount: Int,
    val poolsCount: Int,
    val templatesCount: Int,
    val sessionsCount: Int,
    val setsCount: Int
)

/**
 * 100% оффлайн экспорт и импорт всей Room БД в JSON и выгрузка тренировок в CSV.
 */
@Singleton
class DatabaseBackupManager @Inject constructor(
    private val database: HardbasychDatabase,
    private val exerciseDao: ExerciseDao,
    private val poolDao: WorkoutPoolDao,
    private val templateDao: WorkoutTemplateDao,
    private val sessionDao: WorkoutSessionDao
) {

    suspend fun exportToJson(): Pair<String, BackupStats> = withContext(Dispatchers.IO) {
        val exercises = exerciseDao.observeAll().first()
        val pools = poolDao.observeAll().first()
        val templates = templateDao.observeAllTemplates().first()
        val templateExercises = templateDao.observeAllTemplateExercises().first()
        val sessions = sessionDao.observeAll().first()
        val logs = sessionDao.observeAllLogs().first()
        val sets = sessionDao.observeAllSets().first()

        val root = JSONObject().apply {
            put("app", "Hardbasych")
            put("schemaVersion", 2)
            put("exportedAt", System.currentTimeMillis())

            put("exercises", JSONArray().apply {
                exercises.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("name", e.name)
                        put("slangName", e.slangName)
                        put("aliases", JSONArray(e.aliases))
                        put("description", e.description)
                        put("benefits", e.benefits)
                        put("technique", e.technique)
                        put("primaryMuscle", e.primaryMuscle.name)
                        put("secondaryMuscles", JSONArray(e.secondaryMuscles.map { it.name }))
                        put("equipment", e.equipment.name)
                        put("metricType", e.metricType.name)
                        put("customUnitName", e.customUnitName ?: JSONObject.NULL)
                        put("illustrationRes", e.illustrationRes ?: JSONObject.NULL)
                        put("isCustom", e.isCustom)
                    })
                }
            })

            put("workout_pools", JSONArray().apply {
                pools.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("colorHex", p.colorHex)
                        put("sortOrder", p.sortOrder)
                    })
                }
            })

            put("workout_templates", JSONArray().apply {
                templates.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("poolId", t.poolId)
                        put("name", t.name)
                        put("notes", t.notes)
                        put("lastPerformedAt", t.lastPerformedAt ?: JSONObject.NULL)
                    })
                }
            })

            put("template_exercises", JSONArray().apply {
                templateExercises.forEach { te ->
                    put(JSONObject().apply {
                        put("id", te.id)
                        put("templateId", te.templateId)
                        put("exerciseId", te.exerciseId)
                        put("orderIndex", te.orderIndex)
                        put("defaultSetsCount", te.defaultSetsCount)
                    })
                }
            })

            put("workout_sessions", JSONArray().apply {
                sessions.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("templateId", s.templateId ?: JSONObject.NULL)
                        put("name", s.name)
                        put("startedAt", s.startedAt)
                        put("finishedAt", s.finishedAt ?: JSONObject.NULL)
                        put("notes", s.notes)
                    })
                }
            })

            put("exercise_logs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id)
                        put("sessionId", l.sessionId)
                        put("exerciseId", l.exerciseId)
                        put("recordedAt", l.recordedAt)
                        put("orderIndex", l.orderIndex)
                        put("supersetGroupId", l.supersetGroupId ?: JSONObject.NULL)
                    })
                }
            })

            put("set_entries", JSONArray().apply {
                sets.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("exerciseLogId", s.exerciseLogId)
                        put("setNumber", s.setNumber)
                        put("setType", s.setType.name)
                        put("weight", s.weight?.toDouble() ?: JSONObject.NULL)
                        put("reps", s.reps ?: JSONObject.NULL)
                        put("distance", s.distance?.toDouble() ?: JSONObject.NULL)
                        put("laps", s.laps ?: JSONObject.NULL)
                        put("durationSec", s.durationSec ?: JSONObject.NULL)
                        put("isCompleted", s.isCompleted)
                    })
                }
            })
        }

        val stats = BackupStats(
            exercisesCount = exercises.size,
            poolsCount = pools.size,
            templatesCount = templates.size,
            sessionsCount = sessions.size,
            setsCount = sets.size
        )
        root.toString(2) to stats
    }

    suspend fun importFromJson(jsonString: String): BackupStats = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)
        if (root.optString("app") != "Hardbasych") {
            throw IllegalArgumentException("Файл не является резервной копией Хардбасыча")
        }

        val exercises = root.optJSONArray("exercises").toList { obj ->
            ExerciseEntity(
                id = obj.getLong("id"),
                name = obj.getString("name"),
                slangName = obj.optString("slangName", ""),
                aliases = obj.optJSONArray("aliases").toStringList(),
                description = obj.optString("description", ""),
                benefits = obj.optString("benefits", ""),
                technique = obj.optString("technique", ""),
                primaryMuscle = runCatching {
                    MuscleGroup.valueOf(obj.getString("primaryMuscle"))
                }.getOrDefault(MuscleGroup.FULL_BODY),
                secondaryMuscles = obj.optJSONArray("secondaryMuscles").toStringList().mapNotNull {
                    runCatching { MuscleGroup.valueOf(it) }.getOrNull()
                },
                equipment = runCatching {
                    EquipmentType.valueOf(obj.getString("equipment"))
                }.getOrDefault(EquipmentType.OTHER),
                metricType = runCatching {
                    MetricType.valueOf(obj.getString("metricType"))
                }.getOrDefault(MetricType.WEIGHT_REPS),
                customUnitName = obj.optNullableString("customUnitName"),
                illustrationRes = obj.optNullableString("illustrationRes"),
                isCustom = obj.optBoolean("isCustom", false)
            )
        }

        val pools = root.optJSONArray("workout_pools").toList { obj ->
            WorkoutPoolEntity(
                id = obj.getLong("id"),
                name = obj.getString("name"),
                colorHex = obj.optString("colorHex", "#7DD3FC"),
                sortOrder = obj.optInt("sortOrder", 0)
            )
        }

        val templates = root.optJSONArray("workout_templates").toList { obj ->
            WorkoutTemplateEntity(
                id = obj.getLong("id"),
                poolId = obj.getLong("poolId"),
                name = obj.getString("name"),
                notes = obj.optString("notes", ""),
                lastPerformedAt = obj.optNullableLong("lastPerformedAt")
            )
        }

        val templateExercises = root.optJSONArray("template_exercises").toList { obj ->
            TemplateExerciseEntity(
                id = obj.getLong("id"),
                templateId = obj.getLong("templateId"),
                exerciseId = obj.getLong("exerciseId"),
                orderIndex = obj.optInt("orderIndex", 0),
                defaultSetsCount = obj.optInt("defaultSetsCount", 3)
            )
        }

        val sessions = root.optJSONArray("workout_sessions").toList { obj ->
            WorkoutSessionEntity(
                id = obj.getLong("id"),
                templateId = obj.optNullableLong("templateId"),
                name = obj.getString("name"),
                startedAt = obj.getLong("startedAt"),
                finishedAt = obj.optNullableLong("finishedAt"),
                notes = obj.optString("notes", "")
            )
        }

        val logs = root.optJSONArray("exercise_logs").toList { obj ->
            ExerciseLogEntity(
                id = obj.getLong("id"),
                sessionId = obj.getLong("sessionId"),
                exerciseId = obj.getLong("exerciseId"),
                recordedAt = obj.getLong("recordedAt"),
                orderIndex = obj.optInt("orderIndex", 0),
                supersetGroupId = obj.optNullableInt("supersetGroupId")
            )
        }

        val sets = root.optJSONArray("set_entries").toList { obj ->
            SetEntryEntity(
                id = obj.getLong("id"),
                exerciseLogId = obj.getLong("exerciseLogId"),
                setNumber = obj.getInt("setNumber"),
                setType = runCatching {
                    SetType.valueOf(obj.optString("setType", SetType.NORMAL.name))
                }.getOrDefault(SetType.NORMAL),
                weight = obj.optNullableFloat("weight"),
                reps = obj.optNullableInt("reps"),
                distance = obj.optNullableFloat("distance"),
                laps = obj.optNullableInt("laps"),
                durationSec = obj.optNullableInt("durationSec"),
                isCompleted = obj.optBoolean("isCompleted", false)
            )
        }

        database.withTransaction {
            database.clearAllTables()
            if (exercises.isNotEmpty()) exerciseDao.insertAll(exercises)
            pools.forEach { poolDao.insert(it) }
            templates.forEach { templateDao.insertTemplate(it) }
            if (templateExercises.isNotEmpty()) templateDao.insertTemplateExercises(templateExercises)
            sessions.forEach { sessionDao.insertSession(it) }
            logs.forEach { sessionDao.insertExerciseLog(it) }
            if (sets.isNotEmpty()) sessionDao.insertSetEntries(sets)
        }

        BackupStats(
            exercisesCount = exercises.size,
            poolsCount = pools.size,
            templatesCount = templates.size,
            sessionsCount = sessions.size,
            setsCount = sets.size
        )
    }

    suspend fun exportToCsv(): Pair<String, Int> = withContext(Dispatchers.IO) {
        val sessions = sessionDao.observeCompletedSessions().first()
        val allLogs = sessionDao.observeAllLogs().first()
        val allSets = sessionDao.observeAllSets().first()
        val exercisesById = exerciseDao.observeAll().first().associateBy { it.id }

        val logsBySession = allLogs.groupBy { it.sessionId }
        val setsByLog = allSets.groupBy { it.exerciseLogId }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

        val sb = StringBuilder()
        // UTF-8 BOM для корректного открытия кириллицы в Excel
        sb.append('\uFEFF')
        sb.appendLine("Дата,Тренировка,Упражнение,Подход,Тип,Вес_кг,Повторы,1RM_Эпли,Дистанция_км,Круги,Время_сек,Выполнено")

        var rowsCount = 0
        sessions.forEach { session ->
            val dateStr = dateFormat.format(Date(session.startedAt))
            logsBySession[session.id].orEmpty().sortedBy { it.orderIndex }.forEach { log ->
                val exName = exercisesById[log.exerciseId]?.name ?: "Упражнение #${log.exerciseId}"
                setsByLog[log.id].orEmpty().sortedBy { it.setNumber }.forEach { set ->
                    val w = set.weight
                    val r = set.reps
                    val oneRm = if (w != null && r != null && w > 0f && r > 0) {
                        val v = if (r <= 1) w else w * (1f + r / 30f)
                        "%.1f".format(Locale.US, v)
                    } else ""
                    sb.appendLine(
                        listOf(
                            csvEscape(dateStr),
                            csvEscape(session.name),
                            csvEscape(exName),
                            set.setNumber.toString(),
                            set.setType.name,
                            w?.toString().orEmpty(),
                            r?.toString().orEmpty(),
                            oneRm,
                            set.distance?.toString().orEmpty(),
                            set.laps?.toString().orEmpty(),
                            set.durationSec?.toString().orEmpty(),
                            if (set.isCompleted) "1" else "0"
                        ).joinToString(",")
                    )
                    rowsCount++
                }
            }
        }

        sb.toString() to rowsCount
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun <T> JSONArray?.toList(mapper: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return List(length()) { idx -> mapper(getJSONObject(idx)) }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { idx -> getString(idx) }
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (isNull(key) || !has(key)) null else optLong(key)

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (isNull(key) || !has(key)) null else optInt(key)

    private fun JSONObject.optNullableFloat(key: String): Float? =
        if (isNull(key) || !has(key)) null else optDouble(key).toFloat()
}
