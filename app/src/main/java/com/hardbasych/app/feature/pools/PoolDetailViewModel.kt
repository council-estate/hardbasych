package com.hardbasych.app.feature.pools

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.model.WorkoutTemplateDetails
import com.hardbasych.app.domain.repository.WorkoutPoolRepository
import com.hardbasych.app.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoolDetailUiState(
    val pool: WorkoutPool? = null,
    val templates: List<WorkoutTemplateDetails> = emptyList(),
    val longestAgoTemplateId: Long? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class PoolDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val poolRepository: WorkoutPoolRepository,
    private val sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val poolId: Long = savedStateHandle.get<Long>("poolId") ?: 0L

    val uiState: StateFlow<PoolDetailUiState> = combine(
        poolRepository.observePool(poolId),
        poolRepository.observeTemplatesInPool(poolId)
    ) { pool, templates ->
        // Сортируем так, чтобы тренировка, которую делали дольше всего назад (или никогда), шла первой
        val sorted = templates.sortedWith(
            compareBy<WorkoutTemplateDetails> { it.template.lastPerformedAt ?: Long.MIN_VALUE }
                .thenBy { it.template.id }
        )
        val longestAgoId = sorted.firstOrNull()?.template?.id

        PoolDetailUiState(
            pool = pool,
            templates = sorted,
            longestAgoTemplateId = longestAgoId,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PoolDetailUiState()
    )

    fun startWorkoutFromTemplate(templateId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = sessionRepository.startWorkoutFromTemplate(templateId)
            onStarted(sessionId)
        }
    }

    fun cloneTemplate(sourceTemplateId: Long, onCloned: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = poolRepository.cloneTemplate(sourceTemplateId)
            if (newId != null) {
                onCloned(newId)
            }
        }
    }

    fun deleteTemplate(templateId: Long) {
        viewModelScope.launch {
            poolRepository.deleteTemplate(templateId)
        }
    }
}
