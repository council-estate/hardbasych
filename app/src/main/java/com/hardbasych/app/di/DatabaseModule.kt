package com.hardbasych.app.di

import android.content.Context
import androidx.room.Room
import com.hardbasych.app.data.local.HardbasychDatabase
import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.dao.WorkoutPoolDao
import com.hardbasych.app.data.local.dao.WorkoutSessionDao
import com.hardbasych.app.data.local.dao.WorkoutTemplateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HardbasychDatabase = Room.databaseBuilder(
        context,
        HardbasychDatabase::class.java,
        HardbasychDatabase.DATABASE_NAME
    )
        .addMigrations(HardbasychDatabase.MIGRATION_1_2)
        .build()

    @Provides
    fun provideExerciseDao(db: HardbasychDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun provideWorkoutPoolDao(db: HardbasychDatabase): WorkoutPoolDao = db.workoutPoolDao()

    @Provides
    fun provideWorkoutTemplateDao(db: HardbasychDatabase): WorkoutTemplateDao = db.workoutTemplateDao()

    @Provides
    fun provideWorkoutSessionDao(db: HardbasychDatabase): WorkoutSessionDao = db.workoutSessionDao()
}
