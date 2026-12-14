package com.hardbasych.app.data.repository

import androidx.room.withTransaction
import com.hardbasych.app.data.local.HardbasychDatabase
import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.dao.WorkoutPoolDao
import com.hardbasych.app.data.local.dao.WorkoutTemplateDao
import com.hardbasych.app.data.local.entity.TemplateExerciseEntity
import com.hardbasych.app.data.local.entity.WorkoutPoolEntity
import com.hardbasych.app.data.local.entity.WorkoutTemplateEntity
import com.hardbasych.app.data.mapper.toDomain
import com.hardbasych.app.domain.model.TemplateExerciseItem
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.model.WorkoutPoolSummary
import com.hardbasych.app.domain.model.WorkoutTemplate
import com.hardbasych.app.domain.model.WorkoutTemplateDetails
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutPoolRepositoryImpl @Inject constructor(
    private val database: HardbasychDatabase,
    private val poolDao: WorkoutPoolDao,
    private val templateDao: WorkoutTemplateDao,
    private val exerciseDao: ExerciseDao
) : WorkoutPoolRepository {

    private val seedMutex = Mutex()
    @Volatile
    private var starterPoolsSeeded = false

    override suspend fun ensureStarterPoolsSeeded() {
        if (starterPoolsSeeded) return
        seedMutex.withLock {
            if (starterPoolsSeeded) return
            if (poolDao.count() == 0) {
                val exercises = exerciseDao.observeAll().first()
                if (exercises.isNotEmpty()) {
                    database.withTransaction {
                        val backPoolId = poolDao.insert(
                            WorkoutPoolEntity(
                                name = "День спины",
                                colorHex = "#7DD3FC",
                                sortOrder = 0
                            )
                        )
                        val chestPoolId = poolDao.insert(
                            WorkoutPoolEntity(
                                name = "Грудь и Трицепс",
                                colorHex = "#A78BFA",
                                sortOrder = 1
                            )
                        )
                        val legsPoolId = poolDao.insert(
                            WorkoutPoolEntity(
                                name = "Ноги и Плечи",
                                colorHex = "#34D399",
                                sortOrder = 2
                            )
                        )

                        fun findId(keyword: String): Long? =
                            exercises.firstOrNull {
                                it.name.contains(keyword, ignoreCase = true) ||
                                    it.slangName.contains(keyword, ignoreCase = true)
                            }?.id

                        val backA = templateDao.insertTemplate(
                            WorkoutTemplateEntity(
                                poolId = backPoolId,
                                name = "Спина А — База",
                                notes = "Акцент на ширину и толщину спины"
                            )
                        )
                        listOfNotNull(
                            findId("Становая"),
                            findId("Подтягивания"),
                            findId("Тяга штанги в наклоне"),
                            findId("Подъём штанги на бицепс")
                        ).forEachIndexed { idx, exId ->
                            templateDao.insertTemplateExercises(
                                listOf(
                                    TemplateExerciseEntity(
                                        templateId = backA,
                                        exerciseId = exId,
                                        orderIndex = idx,
                                        defaultSetsCount = if (idx == 0) 4 else 3
                                    )
                                )
                            )
                        }

                        val backB = templateDao.insertTemplate(
                            WorkoutTemplateEntity(
                                poolId = backPoolId,
                                name = "Спина Б — Блоки и изоляция",
                                notes = "Щадящий режим для поясницы",
                                lastPerformedAt = System.currentTimeMillis() - 4L * 24 * 60 * 60 * 1000
                            )
                        )
                        listOfNotNull(
                            findId("Тяга верхнего блока"),
                            findId("Тяга горизонтального блока"),
                            findId("Фейспул"),
                            findId("Молотки")
                        ).forEachIndexed { idx, exId ->
                            templateDao.insertTemplateExercises(
                                listOf(
                                    TemplateExerciseEntity(
                                        templateId = backB,
                                        exerciseId = exId,
                                        orderIndex = idx,
                                        defaultSetsCount = 3
                                    )
                                )
                            )
                        }

                        val chestA = templateDao.insertTemplate(
                            WorkoutTemplateEntity(
                                poolId = chestPoolId,
                                name = "Грудь — Классика",
                                notes = "Горизонтальный + наклонный жим"
                            )
                        )
                        listOfNotNull(
                            findId("Жим штанги лёжа"),
                            findId("Жим гантелей на наклонной"),
                            findId("Кроссовер"),
                            findId("Разгибания рук на трицепс")
                        ).forEachIndexed { idx, exId ->
                            templateDao.insertTemplateExercises(
                                listOf(
                                    TemplateExerciseEntity(
                                        templateId = chestA,
                                        exerciseId = exId,
                                        orderIndex = idx,
                                        defaultSetsCount = if (idx == 0) 4 else 3
                                    )
                                )
                            )
                        }

                        val legsA = templateDao.insertTemplate(
                            WorkoutTemplateEntity(
                                poolId = legsPoolId,
                                name = "Ноги — Тяжёлый присед",
                                notes = "База на квадрицепсы и заднюю цепь"
                            )
                        )
                        listOfNotNull(
                            findId("Приседания со штангой"),
                            findId("Румынская тяга"),
                            findId("Жим ногами"),
                            findId("Армейский жим")
                        ).forEachIndexed { idx, exId ->
                            templateDao.insertTemplateExercises(
                                listOf(
                                    TemplateExerciseEntity(
                                        templateId = legsA,
                                        exerciseId = exId,
                                        orderIndex = idx,
                                        defaultSetsCount = if (idx == 0) 4 else 3
                                    )
                                )
                            )
                        }
                    }
                }
            }
            starterPoolsSeeded = true
        }
    }

    override fun observePoolSummaries(): Flow<List<WorkoutPoolSummary>> = combine(
        poolDao.observeAll(),
        templateDao.observeAllTemplates()
    ) { pools, templates ->
        val grouped = templates.groupBy { it.poolId }
        pools.map { poolEntity ->
            val poolTemplates = grouped[poolEntity.id].orEmpty()
            // Дольше всего не делали: сначала те, что не делали никогда (null), затем с минимальным timestamp
            val recommended = poolTemplates.minWithOrNull(
                compareBy<WorkoutTemplateEntity> { it.lastPerformedAt ?: Long.MIN_VALUE }
                    .thenBy { it.id }
            )
            val mostRecent = poolTemplates.mapNotNull { it.lastPerformedAt }.maxOrNull()
            WorkoutPoolSummary(
                pool = poolEntity.toDomain(),
                templatesCount = poolTemplates.size,
                nextRecommendedTemplateName = recommended?.name,
                lastPerformedAt = mostRecent
            )
        }
    }

    override fun observePool(poolId: Long): Flow<WorkoutPool?> =
        poolDao.observeById(poolId).map { it?.toDomain() }

    override suspend fun createPool(name: String, colorHex: String): Long {
        val nextOrder = poolDao.maxSortOrder() + 1
        return poolDao.insert(
            WorkoutPoolEntity(
                name = name.trim(),
                colorHex = colorHex,
                sortOrder = nextOrder
            )
        )
    }

    override suspend fun updatePool(pool: WorkoutPool) {
        poolDao.update(
            WorkoutPoolEntity(
                id = pool.id,
                name = pool.name.trim(),
                colorHex = pool.colorHex,
                sortOrder = pool.sortOrder
            )
        )
    }

    override suspend fun deletePool(poolId: Long) {
        poolDao.deleteById(poolId)
    }

    override fun observeTemplatesInPool(poolId: Long): Flow<List<WorkoutTemplateDetails>> = combine(
        templateDao.observeByPool(poolId),
        templateDao.observeAllTemplateExercises(),
        exerciseDao.observeAll()
    ) { templates, allTemplateExercises, allExercises ->
        val exercisesById = allExercises.associateBy { it.id }
        val itemsByTemplate = allTemplateExercises.groupBy { it.templateId }

        templates.map { templateEntity ->
            val items = itemsByTemplate[templateEntity.id].orEmpty()
                .sortedBy { it.orderIndex }
                .mapNotNull { link ->
                    val ex = exercisesById[link.exerciseId]?.toDomain() ?: return@mapNotNull null
                    TemplateExerciseItem(
                        id = link.id,
                        templateId = link.templateId,
                        exercise = ex,
                        orderIndex = link.orderIndex,
                        defaultSetsCount = link.defaultSetsCount
                    )
                }
            WorkoutTemplateDetails(
                template = templateEntity.toDomain(),
                exercises = items
            )
        }
    }

    override fun observeTemplateDetails(templateId: Long): Flow<WorkoutTemplateDetails?> = combine(
        templateDao.observeById(templateId),
        templateDao.observeTemplateExercises(templateId),
        exerciseDao.observeAll()
    ) { templateEntity, links, allExercises ->
        if (templateEntity == null) return@combine null
        val exercisesById = allExercises.associateBy { it.id }
        val items = links.sortedBy { it.orderIndex }.mapNotNull { link ->
            val ex = exercisesById[link.exerciseId]?.toDomain() ?: return@mapNotNull null
            TemplateExerciseItem(
                id = link.id,
                templateId = link.templateId,
                exercise = ex,
                orderIndex = link.orderIndex,
                defaultSetsCount = link.defaultSetsCount
            )
        }
        WorkoutTemplateDetails(
            template = templateEntity.toDomain(),
            exercises = items
        )
    }

    override suspend fun saveTemplate(
        poolId: Long,
        templateId: Long?,
        name: String,
        notes: String,
        exercises: List<TemplateExerciseItem>
    ): Long = database.withTransaction {
        val existing = if (templateId != null && templateId > 0L) {
            templateDao.getById(templateId)
        } else {
            null
        }

        val savedTemplateId = if (existing != null) {
            templateDao.updateTemplate(
                existing.copy(
                    name = name.trim(),
                    notes = notes.trim()
                )
            )
            existing.id
        } else {
            templateDao.insertTemplate(
                WorkoutTemplateEntity(
                    poolId = poolId,
                    name = name.trim(),
                    notes = notes.trim(),
                    lastPerformedAt = null
                )
            )
        }

        templateDao.clearTemplateExercises(savedTemplateId)
        if (exercises.isNotEmpty()) {
            templateDao.insertTemplateExercises(
                exercises.mapIndexed { index, item ->
                    TemplateExerciseEntity(
                        templateId = savedTemplateId,
                        exerciseId = item.exercise.id,
                        orderIndex = index,
                        defaultSetsCount = item.defaultSetsCount.coerceIn(1, 20)
                    )
                }
            )
        }

        savedTemplateId
    }

    override suspend fun cloneTemplate(sourceTemplateId: Long): Long? = database.withTransaction {
        val source = templateDao.getById(sourceTemplateId) ?: return@withTransaction null
        val sourceLinks = templateDao.getTemplateExercises(sourceTemplateId)

        val clonedId = templateDao.insertTemplate(
            WorkoutTemplateEntity(
                poolId = source.poolId,
                name = "${source.name} (копия)",
                notes = source.notes,
                lastPerformedAt = null
            )
        )

        if (sourceLinks.isNotEmpty()) {
            templateDao.insertTemplateExercises(
                sourceLinks.mapIndexed { index, link ->
                    TemplateExerciseEntity(
                        templateId = clonedId,
                        exerciseId = link.exerciseId,
                        orderIndex = index,
                        defaultSetsCount = link.defaultSetsCount
                    )
                }
            )
        }

        clonedId
    }

    override suspend fun deleteTemplate(templateId: Long) {
        templateDao.deleteTemplateById(templateId)
    }

    private fun WorkoutPoolEntity.toDomain(): WorkoutPool = WorkoutPool(
        id = id,
        name = name,
        colorHex = colorHex,
        sortOrder = sortOrder
    )

    private fun WorkoutTemplateEntity.toDomain(): WorkoutTemplate = WorkoutTemplate(
        id = id,
        poolId = poolId,
        name = name,
        notes = notes,
        lastPerformedAt = lastPerformedAt
    )
}
