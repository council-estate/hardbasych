package com.hardbasych.app.feature.template

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.model.TemplateExerciseItem
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.GlassSearchBar
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalSlangMode
import com.hardbasych.app.ui.theme.SurfaceDark
import com.hardbasych.app.ui.theme.SurfaceGlassElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    onHapticConfirm: () -> Unit,
    viewModel: TemplateEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var swappingIndex by remember { mutableStateOf<Int?>(null) }

    val inputShape = remember { RoundedCornerShape(HardbasychRadii.Input) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SurfaceGlassElevated,
        unfocusedContainerColor = SurfaceGlassElevated,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = GlassBorderLight,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top bar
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
                    text = if (uiState.isEditMode) "Конструктор шаблона" else "Новый шаблон",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 6.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Template name & notes
                item(key = "header_fields") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = uiState.name,
                            onValueChange = viewModel::onNameChange,
                            label = { Text("Название тренировки *") },
                            placeholder = { Text("Например: Спина А — База") },
                            isError = uiState.nameError != null,
                            supportingText = uiState.nameError?.let { err -> { Text(err) } },
                            singleLine = true,
                            shape = inputShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = viewModel::onNotesChange,
                            label = { Text("Заметки (опционально)") },
                            placeholder = { Text("Акцент, темп или особенности дня") },
                            minLines = 2,
                            maxLines = 3,
                            shape = inputShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Section header
                item(key = "exercises_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Упражнения (${uiState.exercises.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Замена на аналог в 1 тап",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Exercise rows
                itemsIndexed(
                    items = uiState.exercises,
                    key = { index, item -> "${index}_${item.exercise.id}" }
                ) { index, item ->
                    TemplateExerciseRowCard(
                        index = index,
                        totalCount = uiState.exercises.size,
                        item = item,
                        onMoveUp = {
                            onHapticTick()
                            viewModel.moveExercise(index, index - 1)
                        },
                        onMoveDown = {
                            onHapticTick()
                            viewModel.moveExercise(index, index + 1)
                        },
                        onDecreaseSets = {
                            onHapticTick()
                            viewModel.updateSetsCount(index, -1)
                        },
                        onIncreaseSets = {
                            onHapticTick()
                            viewModel.updateSetsCount(index, 1)
                        },
                        onQuickSwapClick = {
                            onHapticClick()
                            swappingIndex = index
                        },
                        onRemoveClick = {
                            onHapticTick()
                            viewModel.removeExerciseAt(index)
                        }
                    )
                }

                // Add exercise button
                item(key = "add_exercise_btn") {
                    OutlinedButton(
                        onClick = {
                            onHapticClick()
                            showAddSheet = true
                        },
                        shape = RoundedCornerShape(HardbasychRadii.Button),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Добавить упражнение",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Bottom Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.saveTemplate {
                            onHapticConfirm()
                            onSaved()
                        }
                    },
                    enabled = !uiState.isSaving,
                    shape = RoundedCornerShape(HardbasychRadii.Button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (uiState.isSaving) "Сохранение..." else "Сохранить шаблон",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    // Bottom Sheet: Add exercise from catalog
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceDark
        ) {
            ExercisePickerSheetContent(
                title = "Добавить упражнение",
                subtitle = "Поиск по официальным и «пацанским» названиям",
                exercises = allExercises,
                initialMuscleFilter = null,
                excludedExerciseId = null,
                onSelect = { exercise ->
                    onHapticConfirm()
                    viewModel.addExercise(exercise)
                    showAddSheet = false
                },
                onHapticTick = onHapticTick
            )
        }
    }

    // Bottom Sheet: Quick Swap for same muscle group analog
    swappingIndex?.let { index ->
        val currentItem = uiState.exercises.getOrNull(index)
        if (currentItem != null) {
            ModalBottomSheet(
                onDismissRequest = { swappingIndex = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = SurfaceDark
            ) {
                ExercisePickerSheetContent(
                    title = "Замена на аналог",
                    subtitle = "Вместо: ${currentItem.exercise.name}",
                    exercises = allExercises,
                    initialMuscleFilter = currentItem.exercise.primaryMuscle,
                    excludedExerciseId = currentItem.exercise.id,
                    onSelect = { replacement ->
                        onHapticConfirm()
                        viewModel.swapExerciseAt(index, replacement)
                        swappingIndex = null
                    },
                    onHapticTick = onHapticTick
                )
            }
        }
    }
}

@Composable
private fun TemplateExerciseRowCard(
    index: Int,
    totalCount: Int,
    item: TemplateExerciseItem,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDecreaseSets: () -> Unit,
    onIncreaseSets: () -> Unit,
    onQuickSwapClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val slangMode = LocalSlangMode.current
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
                    text = "${index + 1}. ${item.exercise.displayTitle(slangMode)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                item.exercise.subtitleName(slangMode)?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassTagBadge(text = item.exercise.primaryMuscle.labelRu, accent = true)
                    GlassTagBadge(text = item.exercise.equipment.labelRu)
                }
            }

            // Reorder & Delete controls
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = index > 0,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Выше",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = index < totalCount - 1,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Ниже",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Удалить",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom control row: Sets stepper + Quick Swap analog button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecreaseSets,
                    enabled = item.defaultSetsCount > 1,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Меньше подходов",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "${item.defaultSetsCount} подх.",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(
                    onClick = onIncreaseSets,
                    enabled = item.defaultSetsCount < 20,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Больше подходов",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onQuickSwapClick,
                shape = RoundedCornerShape(HardbasychRadii.Chip),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Заменить",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ExercisePickerSheetContent(
    title: String,
    subtitle: String,
    exercises: List<Exercise>,
    initialMuscleFilter: MuscleGroup?,
    excludedExerciseId: Long?,
    onSelect: (Exercise) -> Unit,
    onHapticTick: () -> Unit
) {
    val slangMode = LocalSlangMode.current
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember(initialMuscleFilter) { mutableStateOf(initialMuscleFilter) }

    val filtered = remember(exercises, query, selectedMuscle, excludedExerciseId) {
        val trimmed = query.trim()
        exercises.filter { ex ->
            if (excludedExerciseId != null && ex.id == excludedExerciseId) return@filter false
            // Если пользователь ввёл поисковый запрос — ищем сразу по ВСЕЙ базе упражнений, а не только по фильтру мышц
            val matchesMuscle = trimmed.isNotEmpty() || selectedMuscle == null ||
                ex.primaryMuscle == selectedMuscle ||
                selectedMuscle in ex.secondaryMuscles
            val matchesQuery = trimmed.isEmpty() ||
                ex.name.contains(trimmed, ignoreCase = true) ||
                ex.slangName.contains(trimmed, ignoreCase = true) ||
                ex.aliases.any { it.contains(trimmed, ignoreCase = true) }
            matchesMuscle && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            GlassSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Поиск: жим, тяга, бицуха..."
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "all_muscles") {
                GlassFilterChip(
                    label = "Все мышцы",
                    selected = selectedMuscle == null,
                    onClick = {
                        onHapticTick()
                        selectedMuscle = null
                    }
                )
            }
            items(
                items = MuscleGroup.entries,
                key = { it.name }
            ) { muscle ->
                GlassFilterChip(
                    label = muscle.labelRu,
                    selected = selectedMuscle == muscle,
                    onClick = {
                        onHapticTick()
                        selectedMuscle = if (selectedMuscle == muscle) null else muscle
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Подходящих упражнений не найдено",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = filtered,
                    key = { it.id }
                ) { exercise ->
                    GlassCard(
                        onClick = { onSelect(exercise) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = exercise.displayTitle(slangMode),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        exercise.subtitleName(slangMode)?.let { sub ->
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassTagBadge(text = exercise.primaryMuscle.labelRu, accent = true)
                            GlassTagBadge(text = exercise.equipment.labelRu)
                        }
                    }
                }
            }
        }
    }
}
