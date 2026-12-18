package com.hardbasych.app.data.local.seed

import com.hardbasych.app.data.local.entity.ExerciseEntity

/**
 * Расширенная оффлайн-база упражнений Хардбасыча (120+ упражнений по всем группам мышц и инвентарю).
 * Разделена на модули и готова к дальнейшему расширению.
 */
object ExerciseSeedData {

    fun defaultExercises(): List<ExerciseEntity> = buildList {
        addAll(ExerciseSeedUpperBody.exercises())
        addAll(ExerciseSeedLowerAndArms.exercises())
        addAll(ExerciseSeedCoreAndCardio.exercises())
        addAll(ExerciseSeedExtended.exercises())
    }
}
