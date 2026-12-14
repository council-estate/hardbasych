package com.hardbasych.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.hardbasych.app.data.local.converter.RoomConverters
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

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutPoolEntity::class,
        WorkoutTemplateEntity::class,
        TemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        ExerciseLogEntity::class,
        SetEntryEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
abstract class HardbasychDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutPoolDao(): WorkoutPoolDao
    abstract fun workoutTemplateDao(): WorkoutTemplateDao
    abstract fun workoutSessionDao(): WorkoutSessionDao

    companion object {
        const val DATABASE_NAME = "hardbasych.db"
    }
}
