package com.hardbasych.app.feature.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.AnalyticsPeriod
import com.hardbasych.app.domain.model.LoggedExerciseSummary
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.LocalSlangMode

@Composable
fun AnalyticsScreen(
    onExerciseAnalyticsClick: (Long) -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val overview = uiState.overview

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Аналитика",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Прогресс, активность и распределение нагрузки",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Period filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AnalyticsPeriod.entries, key = { it.name }) { period ->
                    GlassFilterChip(
                        label = period.labelRu,
                        selected = uiState.selectedPeriod == period,
                        onClick = {
                            onHapticTick()
                            viewModel.onPeriodSelect(period)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 4.dp,
                    bottom = bottomPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // KPI Summary Row
                item(key = "kpi_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMiniCard(
                            label = "Тренировок",
                            value = overview.totalWorkouts.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            label = "Подходов",
                            value = overview.totalCompletedSets.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            label = "Тоннаж",
                            value = formatTonnageShort(overview.totalTonnageKg),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Activity Heatmap Card
                item(key = "heatmap") {
                    GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Календарь активности (16 недель)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ActivityHeatmapCalendar(days = overview.heatmapDays)
                    }
                }

                // Muscle Distribution Card
                item(key = "muscle_dist") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Распределение по группам мышц",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MuscleDistributionBars(items = overview.muscleDistribution)
                    }
                }

                // Per-exercise progress section header
                item(key = "exercises_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShowChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Графики по упражнениям",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                if (overview.loggedExercises.isEmpty()) {
                    item(key = "no_logged_exercises") {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Пока нет завершённых тренировок с упражнениями. Заверши тренировку, и здесь появятся графики 1RM, веса и тоннажа.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = overview.loggedExercises,
                        key = { it.exercise.id }
                    ) { summary ->
                        LoggedExerciseAnalyticsCard(
                            summary = summary,
                            onClick = {
                                onHapticClick()
                                onExerciseAnalyticsClick(summary.exercise.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        elevated = true,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun LoggedExerciseAnalyticsCard(
    summary: LoggedExerciseSummary,
    onClick: () -> Unit
) {
    val slangMode = LocalSlangMode.current
    GlassCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.exercise.displayTitle(slangMode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassTagBadge(text = summary.bestValueLabel, accent = true)
                    GlassTagBadge(text = "Сессий: ${summary.sessionsCount}")
                    GlassTagBadge(text = summary.exercise.primaryMuscle.labelRu)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun formatTonnageShort(kg: Float): String = when {
    kg >= 1_000_000f -> "%.1fМ".format(kg / 1_000_000f)
    kg >= 1_000f -> "%.1fт".format(kg / 1_000f)
    else -> "${kg.toInt()} кг"
}
