package com.hardbasych.app.data.mapper

import com.hardbasych.app.data.local.entity.ExerciseEntity
import com.hardbasych.app.domain.model.Exercise

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    slangName = slangName,
    aliases = aliases,
    description = description,
    benefits = benefits,
    technique = technique,
    primaryMuscle = primaryMuscle,
    secondaryMuscles = secondaryMuscles,
    equipment = equipment,
    metricType = metricType,
    customUnitName = customUnitName,
    illustrationRes = illustrationRes,
    isCustom = isCustom
)

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    slangName = slangName,
    aliases = aliases,
    description = description,
    benefits = benefits,
    technique = technique,
    primaryMuscle = primaryMuscle,
    secondaryMuscles = secondaryMuscles,
    equipment = equipment,
    metricType = metricType,
    customUnitName = customUnitName,
    illustrationRes = illustrationRes,
    isCustom = isCustom
)
