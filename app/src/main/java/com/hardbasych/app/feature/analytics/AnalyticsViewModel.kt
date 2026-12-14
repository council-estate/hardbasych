package com.hardbasych.app.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.AnalyticsOverview
import com.hardbasych.app.domain.model.AnalyticsPeriod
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

data class AnalyticsOverviewUiState(
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.MONTH_3,
    val overview: AnalyticsOverview = AnalyticsOverview(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(AnalyticsPeriod.MONTH_3)

    val uiState: StateFlow<AnalyticsOverviewUiState> = selectedPeriod
        .flatMapLatest { period ->
            analyticsRepository.observeOverview(period).map { overview ->
                AnalyticsOverviewUiState(
                    selectedPeriod = period,
                    overview = overview,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AnalyticsOverviewUiState()
        )

    fun onPeriodSelect(period: AnalyticsPeriod) {
        selectedPeriod.value = period
    }
}
