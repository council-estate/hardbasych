package com.hardbasych.app.feature.analytics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.AnalyticsPeriod
import com.hardbasych.app.domain.model.ExerciseAnalyticsData
import com.hardbasych.app.domain.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ExerciseAnalyticsUiState(
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.MONTH_3,
    val data: ExerciseAnalyticsData? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExerciseAnalyticsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val exerciseId: Long = savedStateHandle.get<Long>("exerciseId") ?: 0L
    private val selectedPeriod = MutableStateFlow(AnalyticsPeriod.MONTH_3)

    val uiState: StateFlow<ExerciseAnalyticsUiState> = selectedPeriod
        .flatMapLatest { period ->
            analyticsRepository.observeExerciseAnalytics(exerciseId, period).map { data ->
                ExerciseAnalyticsUiState(
                    selectedPeriod = period,
                    data = data,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExerciseAnalyticsUiState()
        )

    fun onPeriodSelect(period: AnalyticsPeriod) {
        selectedPeriod.value = period
    }
}
