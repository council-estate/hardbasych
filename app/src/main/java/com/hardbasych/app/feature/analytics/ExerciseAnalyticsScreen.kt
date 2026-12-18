package com.hardbasych.app.feature.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.AnalyticsPeriod
import com.hardbasych.app.domain.model.ChartPoint
import com.hardbasych.app.domain.model.ExerciseSessionPoint
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.AccentSecondary
import com.hardbasych.app.ui.theme.AccentSky
import com.hardbasych.app.ui.theme.AccentTertiary
import com.hardbasych.app.ui.theme.LocalSlangMode
import com.hardbasych.app.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseAnalyticsScreen(
    onBackClick: () -> Unit,
    onHapticTick: () -> Unit,
    viewModel: ExerciseAnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val data = uiState.data

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onHapticTick()
                        onBackClick()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    val slangMode = LocalSlangMode.current
                    Text(
                        text = data?.exercise?.displayTitle(slangMode) ?: "Прогресс упражнения",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (data != null) {
                        Text(
                            text = "${data.exercise.primaryMuscle.labelRu} • ${data.exercise.metricType.labelRu}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Period filter chips: 1М, 3М, 6М, 1Г, Всё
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

            if (data == null && !uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Упражнение не найдено",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (data != null) {
                val points = data.points
                val metricType = data.exercise.metricType
                val unit = data.exercise.customUnitName?.takeIf { it.isNotBlank() } ?: ""

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Best stats summary row
                    item(key = "summary_stats") {
                        ExerciseBestStatsRow(
                            metricType = metricType,
                            customUnit = unit,
                            points = points
                        )
                    }

                    // Primary Chart + Secondary Chart based on MetricType
                    when (metricType) {
                        MetricType.WEIGHT_REPS -> {
                            item(key = "weight_1rm_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Макс. вес и расчётный 1RM (Эпли)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.maxWeight,
                                                secondaryValue = it.bestEstimated1Rm
                                            )
                                        },
                                        primaryLabel = "Макс. вес (кг)",
                                        secondaryLabel = "1RM Эпли (кг)",
                                        primaryColor = AccentSky,
                                        secondaryColor = AccentTertiary
                                    )
                                }
                            }

                            item(key = "weight_to_reps_chart") {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Вес к повторениям (кривая силы)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = data.weightByReps.map {
                                            ChartPoint(
                                                timestamp = it.reps.toLong(),
                                                label = "${it.reps} повт.",
                                                value = it.maxWeightKg
                                            )
                                        },
                                        primaryLabel = "Макс. вес на кол-во повторений (кг)",
                                        primaryColor = AccentSecondary
                                    )
                                    if (data.weightByReps.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            data.weightByReps.forEach { pt ->
                                                GlassTagBadge(
                                                    text = "${pt.reps}× • ${formatNum(pt.maxWeightKg)} кг",
                                                    accent = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "tonnage_chart") {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Суммарный тоннаж за тренировку",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressBarChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.totalTonnage
                                            )
                                        },
                                        barColor = SuccessGreen
                                    )
                                }
                            }
                        }

                        MetricType.REPS_ONLY -> {
                            item(key = "max_reps_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Макс. повторений в подходе",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.maxReps.toFloat()
                                            )
                                        },
                                        primaryLabel = "Макс. повторы"
                                    )
                                }
                            }
                            item(key = "total_reps_chart") {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Сумма повторений за тренировку",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressBarChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.totalReps.toFloat()
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        MetricType.TIME -> {
                            item(key = "time_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Лучшее время подхода (сек)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.maxDurationSec.toFloat()
                                            )
                                        },
                                        primaryLabel = "Макс. время",
                                        unitSuffix = "с"
                                    )
                                }
                            }
                        }

                        MetricType.DISTANCE_TIME -> {
                            item(key = "distance_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Дистанция за тренировку (км)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.totalDistance
                                            )
                                        },
                                        primaryLabel = "Дистанция (км)"
                                    )
                                }
                            }
                            item(key = "cardio_time_chart") {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Суммарное время (сек)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressBarChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.totalDurationSec.toFloat()
                                            )
                                        },
                                        unitSuffix = "с"
                                    )
                                }
                            }
                        }

                        MetricType.LAPS_TIME -> {
                            item(key = "laps_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Круги за тренировку",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressBarChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.totalLaps.toFloat()
                                            )
                                        },
                                        barColor = AccentSky
                                    )
                                }
                            }
                        }

                        MetricType.CUSTOM -> {
                            item(key = "custom_chart") {
                                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Максимум ($unit)".trim(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ProgressLineChart(
                                        points = points.map {
                                            ChartPoint(
                                                timestamp = it.timestamp,
                                                label = formatShortDate(it.timestamp),
                                                value = it.maxCustomValue
                                            )
                                        },
                                        primaryLabel = unit.ifEmpty { "Значение" }
                                    )
                                }
                            }
                        }
                    }

                    // Session history log for this exercise
                    if (points.isNotEmpty()) {
                        item(key = "history_header") {
                            Text(
                                text = "История по сессиям (${points.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        items(
                            items = points.reversed(),
                            key = { "${it.sessionId}_${it.timestamp}" }
                        ) { point ->
                            SessionPointRowCard(
                                point = point,
                                metricType = metricType,
                                customUnit = unit
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseBestStatsRow(
    metricType: MetricType,
    customUnit: String,
    points: List<ExerciseSessionPoint>
) {
    val stats: List<Pair<String, String>> = remember(metricType, customUnit, points) {
        when (metricType) {
            MetricType.WEIGHT_REPS -> {
                val maxW = points.maxOfOrNull { it.maxWeight } ?: 0f
                val max1Rm = points.maxOfOrNull { it.bestEstimated1Rm } ?: 0f
                val maxTon = points.maxOfOrNull { it.totalTonnage } ?: 0f
                listOf(
                    "Макс. вес" to "${formatNum(maxW)} кг",
                    "Расч. 1RM" to "${formatNum(max1Rm)} кг",
                    "Макс. тоннаж" to "${formatNum(maxTon)} кг"
                )
            }
            MetricType.REPS_ONLY -> {
                val maxR = points.maxOfOrNull { it.maxReps } ?: 0
                val maxTot = points.maxOfOrNull { it.totalReps } ?: 0
                listOf(
                    "Макс. в подх." to "$maxR повт.",
                    "Макс. сумма" to "$maxTot повт."
                )
            }
            MetricType.TIME -> {
                val maxT = points.maxOfOrNull { it.maxDurationSec } ?: 0
                val maxTot = points.maxOfOrNull { it.totalDurationSec } ?: 0
                listOf(
                    "Лучшее время" to "${maxT}с",
                    "Макс. сумма" to "${maxTot}с"
                )
            }
            MetricType.DISTANCE_TIME -> {
                val maxD = points.maxOfOrNull { it.totalDistance } ?: 0f
                val totalDist = points.sumOf { it.totalDistance.toDouble() }.toFloat()
                val totalSec = points.sumOf { it.totalDurationSec }
                val avgPace = formatPace(totalDist, totalSec)
                listOf(
                    "Макс. дист." to "${formatNum(maxD)} км",
                    "Ср. темп" to avgPace
                )
            }
            MetricType.LAPS_TIME -> {
                val maxL = points.maxOfOrNull { it.totalLaps } ?: 0
                val maxT = points.maxOfOrNull { it.totalDurationSec } ?: 0
                listOf(
                    "Макс. кругов" to "$maxL",
                    "Макс. время" to "${maxT}с"
                )
            }
            MetricType.CUSTOM -> {
                val maxV = points.maxOfOrNull { it.maxCustomValue } ?: 0f
                val maxTot = points.maxOfOrNull { it.totalCustomValue } ?: 0f
                listOf(
                    "Максимум" to "${formatNum(maxV)} $customUnit".trim(),
                    "Макс. сумма" to "${formatNum(maxTot)} $customUnit".trim()
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        stats.forEach { (label, value) ->
            GlassCard(
                elevated = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SessionPointRowCard(
    point: ExerciseSessionPoint,
    metricType: MetricType,
    customUnit: String
) {
    val dateLabel = remember(point.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale("ru")).format(Date(point.timestamp))
    }

    GlassCard(
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = point.sessionName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateLabel • ${point.completedSetsCount} подх.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                when (metricType) {
                    MetricType.WEIGHT_REPS -> {
                        GlassTagBadge(text = "${formatNum(point.maxWeight)} кг", accent = true)
                        GlassTagBadge(text = "1RM ${formatNum(point.bestEstimated1Rm)}")
                    }
                    MetricType.REPS_ONLY -> {
                        GlassTagBadge(text = "Макс. ${point.maxReps}", accent = true)
                        GlassTagBadge(text = "Σ ${point.totalReps}")
                    }
                    MetricType.TIME -> {
                        GlassTagBadge(text = "${point.maxDurationSec}с", accent = true)
                    }
                    MetricType.DISTANCE_TIME -> {
                        GlassTagBadge(text = "${formatNum(point.totalDistance)} км", accent = true)
                        GlassTagBadge(text = formatPace(point.totalDistance, point.totalDurationSec))
                    }
                    MetricType.LAPS_TIME -> {
                        GlassTagBadge(text = "${point.totalLaps} кр.", accent = true)
                        GlassTagBadge(text = "${point.totalDurationSec}с")
                    }
                    MetricType.CUSTOM -> {
                        GlassTagBadge(
                            text = "${formatNum(point.maxCustomValue)} $customUnit".trim(),
                            accent = true
                        )
                    }
                }
            }
        }
    }
}

private fun formatShortDate(timestamp: Long): String =
    SimpleDateFormat("dd.MM", Locale.getDefault()).format(Date(timestamp))

private fun formatNum(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else "%.1f".format(value)

private fun formatPace(distanceKm: Float, durationSec: Int): String {
    if (distanceKm <= 0.01f || durationSec <= 0) return "—"
    val secPerKm = (durationSec / distanceKm).toInt()
    val min = secPerKm / 60
    val sec = secPerKm % 60
    return "%d:%02d /км".format(min, sec)
}
