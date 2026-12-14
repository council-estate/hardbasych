package com.hardbasych.app.feature.catalog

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.GlassSearchBar
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalSlangMode

@Composable
fun ExerciseCatalogScreen(
    onExerciseClick: (Long) -> Unit,
    onCreateExerciseClick: () -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: ExerciseCatalogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HardbasychBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        onHapticClick()
                        onCreateExerciseClick()
                    },
                    shape = RoundedCornerShape(HardbasychRadii.Fab),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(bottom = bottomPadding.calculateBottomPadding())
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Создать упражнение"
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Хардбасыч",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Справочник упражнений • ${uiState.exercises.size} из ${uiState.totalCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.hasActiveFilters) {
                        TextButton(
                            onClick = {
                                onHapticTick()
                                viewModel.clearFilters()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Сброс")
                        }
                    }
                }

                // Instant Search Bar (official + slang + aliases)
                GlassSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Поиск: жим, становая, бицуха...",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Muscle Group Filters
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = MuscleGroup.entries,
                        key = { it.name }
                    ) { muscle ->
                        GlassFilterChip(
                            label = muscle.labelRu,
                            selected = uiState.selectedMuscle == muscle,
                            onClick = {
                                onHapticTick()
                                viewModel.onMuscleFilterToggle(muscle)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Equipment Filters
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = EquipmentType.entries,
                        key = { it.name }
                    ) { equipment ->
                        GlassFilterChip(
                            label = equipment.labelRu,
                            selected = uiState.selectedEquipment == equipment,
                            onClick = {
                                onHapticTick()
                                viewModel.onEquipmentFilterToggle(equipment)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Exercise List
                if (!uiState.isLoading && uiState.exercises.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Упражнения не найдены",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Попробуй изменить запрос или сбросить фильтры — или добавь своё кнопкой +",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = bottomPadding.calculateBottomPadding() + 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.exercises,
                            key = { it.id }
                        ) { exercise ->
                            ExerciseCatalogCard(
                                exercise = exercise,
                                onClick = {
                                    onHapticClick()
                                    onExerciseClick(exercise.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseCatalogCard(
    exercise: Exercise,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = exercise.displayTitle(slangMode),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                exercise.subtitleName(slangMode)?.let { subtitle ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassTagBadge(text = exercise.primaryMuscle.labelRu, accent = true)
                    GlassTagBadge(text = exercise.equipment.labelRu)
                    GlassTagBadge(
                        text = exercise.customUnitName?.takeIf { it.isNotBlank() }
                            ?: exercise.metricType.shortLabelRu
                    )
                    if (exercise.isCustom) {
                        GlassTagBadge(text = "Своё", accent = true)
                    }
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
