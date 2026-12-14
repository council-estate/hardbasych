package com.hardbasych.app.di

import com.hardbasych.app.data.repository.AnalyticsRepositoryImpl
import com.hardbasych.app.data.repository.ExerciseRepositoryImpl
import com.hardbasych.app.data.repository.WorkoutPoolRepositoryImpl
import com.hardbasych.app.data.repository.WorkoutSessionRepositoryImpl
import com.hardbasych.app.domain.repository.AnalyticsRepository
import com.hardbasych.app.domain.repository.ExerciseRepository
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExerciseRepository(
        impl: ExerciseRepositoryImpl
    ): ExerciseRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutPoolRepository(
        impl: WorkoutPoolRepositoryImpl
    ): WorkoutPoolRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutSessionRepository(
        impl: WorkoutSessionRepositoryImpl
    ): WorkoutSessionRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(
        impl: AnalyticsRepositoryImpl
    ): AnalyticsRepository
}
