package com.hardbasych.app.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.ActiveWorkoutDetails
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.LocalSlangMode
import com.hardbasych.app.ui.theme.SurfaceDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutHistoryScreen(
    onBackClick: () -> Unit,
    onEditWorkout: (Long) -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    viewModel: WorkoutHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var deletingWorkout by remember { mutableStateOf<ActiveWorkoutDetails?>(null) }

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = {
                        onHapticTick()
                        onBackClick()
                    },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "История тренировок",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (!uiState.isLoading && uiState.workouts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "История пока пуста",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Завершённые тренировки будут автоматически сохраняться здесь",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.workouts,
                        key = { it.session.id }
                    ) { details ->
                        HistoryWorkoutCard(
                            details = details,
                            onEditClick = {
                                onHapticClick()
                                onEditWorkout(details.session.id)
                            },
                            onDeleteClick = {
                                onHapticTick()
                                deletingWorkout = details
                            }
                        )
                    }
                }
            }
        }
    }

    deletingWorkout?.let { details ->
        AlertDialog(
            onDismissRequest = { deletingWorkout = null },
            containerColor = SurfaceDark,
            title = { Text("Удалить запись?") },
            text = { Text("Тренировка «${details.session.name}» будет удалена из истории.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingWorkout = null
                        onHapticClick()
                        viewModel.deleteWorkout(details.session.id)
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWorkout = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun HistoryWorkoutCard(
    details: ActiveWorkoutDetails,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateLabel = remember(details.session.startedAt) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("ru")).format(Date(details.session.startedAt))
    }
    val durationMin = remember(details.session.startedAt, details.session.finishedAt) {
        val end = details.session.finishedAt ?: details.session.startedAt
        (((end - details.session.startedAt).coerceAtLeast(0L)) / 60_000L).coerceAtLeast(1L)
    }
    val completedSets = remember(details.exerciseLogs) {
        details.exerciseLogs.sumOf { log -> log.sets.count { it.isCompleted } }
    }

    GlassCard(
        elevated = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = details.session.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Редактировать тренировку",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTagBadge(text = "$durationMin мин", accent = true)
            GlassTagBadge(text = "Упр.: ${details.exerciseLogs.size}")
            GlassTagBadge(text = "Подх.: $completedSets")
        }

        if (details.session.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = details.session.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (details.exerciseLogs.isNotEmpty()) {
            val slangMode = LocalSlangMode.current
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                details.exerciseLogs.forEach { log ->
                    val doneSets = log.sets.filter { it.isCompleted }.ifEmpty { log.sets }
                    val summary = doneSets.joinToString("  •  ") { set ->
                        formatSetShort(set, log.exercise.metricType, log.exercise.customUnitName)
                    }
                    Column {
                        Text(
                            text = log.exercise.displayTitle(slangMode),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (summary.isNotBlank()) {
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatSetShort(
    set: SetEntry,
    metricType: MetricType,
    customUnitName: String?
): String = when (metricType) {
    MetricType.WEIGHT_REPS -> {
        val w = set.weight?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: "—"
        val r = set.reps?.toString() ?: "—"
        "${w}кг×$r"
    }
    MetricType.REPS_ONLY -> {
        val extra = set.weight?.let { w ->
            if (w != 0f) {
                val formatted = if (w % 1f == 0f) w.toInt().toString() else w.toString()
                " (${if (w > 0) "+" else ""}${formatted}кг)"
            } else ""
        }.orEmpty()
        "${set.reps ?: "—"} повт.$extra"
    }
    MetricType.TIME -> "${set.durationSec ?: "—"}с"
    MetricType.DISTANCE_TIME -> "${set.distance ?: "—"}км / ${set.durationSec ?: "—"}с"
    MetricType.LAPS_TIME -> "${set.laps ?: "—"} кр. / ${set.durationSec ?: "—"}с"
    MetricType.CUSTOM -> {
        val v = set.weight?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: "—"
        val u = customUnitName?.takeIf { it.isNotBlank() } ?: ""
        "$v $u".trim()
    }
}
