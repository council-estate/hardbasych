package com.hardbasych.app.feature.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.components.MuscleHighlightDiagram
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalSlangMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    onBackClick: () -> Unit,
    onOpenAnalytics: (Long) -> Unit,
    onHapticClick: () -> Unit,
    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = {
                        onHapticClick()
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
                    text = "Карточка упражнения",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )

                if (uiState.exercise?.isCustom == true) {
                    IconButton(
                        onClick = {
                            onHapticClick()
                            showDeleteDialog = true
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Удалить упражнение",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            val exercise = uiState.exercise
            if (exercise == null && !uiState.isLoading) {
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
            } else if (exercise != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Title & Badges Card
                    val slangMode = LocalSlangMode.current
                    GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = exercise.displayTitle(slangMode),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        exercise.subtitleName(slangMode)?.let { sub ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (slangMode) "Официально: $sub" else "По-пацански: $sub",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassTagBadge(text = exercise.primaryMuscle.labelRu, accent = true)
                            exercise.secondaryMuscles.forEach { secondary ->
                                GlassTagBadge(text = secondary.labelRu)
                            }
                            GlassTagBadge(text = exercise.equipment.labelRu)
                            val metricLabel = if (!exercise.customUnitName.isNullOrBlank()) {
                                "${exercise.metricType.labelRu} (${exercise.customUnitName})"
                            } else {
                                exercise.metricType.labelRu
                            }
                            GlassTagBadge(text = metricLabel)
                        }

                        if (exercise.aliases.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Синонимы: ${exercise.aliases.joinToString(", ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                onHapticClick()
                                onOpenAnalytics(exercise.id)
                            },
                            shape = RoundedCornerShape(HardbasychRadii.Button),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShowChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Графики прогресса",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Vector Muscle Highlight Card
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Задействованные мышцы",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        MuscleHighlightDiagram(
                            primaryMuscle = exercise.primaryMuscle,
                            secondaryMuscles = exercise.secondaryMuscles
                        )
                    }

                    // Description
                    if (exercise.description.isNotBlank()) {
                        InfoSectionCard(
                            title = "Описание",
                            body = exercise.description
                        )
                    }

                    // Benefits
                    if (exercise.benefits.isNotBlank()) {
                        InfoSectionCard(
                            title = "Польза",
                            body = exercise.benefits
                        )
                    }

                    // Technique
                    if (exercise.technique.isNotBlank()) {
                        InfoSectionCard(
                            title = "Техника выполнения",
                            body = exercise.technique
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить упражнение?") },
            text = { Text("Пользовательское упражнение будет удалено из локальной базы данных.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onHapticClick()
                        viewModel.deleteCustomExercise(onDeleted = onBackClick)
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    body: String
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
