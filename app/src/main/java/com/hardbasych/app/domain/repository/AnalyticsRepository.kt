package com.hardbasych.app.domain.repository

import com.hardbasych.app.domain.model.AnalyticsOverview
import com.hardbasych.app.domain.model.AnalyticsPeriod
import com.hardbasych.app.domain.model.ExerciseAnalyticsData
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun observeOverview(period: AnalyticsPeriod): Flow<AnalyticsOverview>
    fun observeExerciseAnalytics(
        exerciseId: Long,
        period: AnalyticsPeriod
    ): Flow<ExerciseAnalyticsData?>
}
