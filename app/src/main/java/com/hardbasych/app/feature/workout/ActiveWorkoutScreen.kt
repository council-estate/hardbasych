package com.hardbasych.app.feature.workout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.ActiveExerciseLog
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.model.SetEntry
import com.hardbasych.app.domain.model.SetType
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.GlassSearchBar
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.AccentSecondary
import com.hardbasych.app.ui.theme.AccentSky
import com.hardbasych.app.ui.theme.AccentTertiary
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.GlassBorderSubtle
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalSlangMode
import com.hardbasych.app.ui.theme.SuccessGreen
import com.hardbasych.app.ui.theme.SurfaceDark
import com.hardbasych.app.ui.theme.SurfaceGlass
import com.hardbasych.app.ui.theme.SurfaceGlassElevated

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale

private val SupersetColors = listOf(
    AccentTertiary,
    Color(0xFFFB923C),
    Color(0xFFF472B6),
    SuccessGreen
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    onBackClick: () -> Unit,
    onWorkoutFinished: () -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    viewModel: ActiveWorkoutViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val pools by viewModel.pools.collectAsStateWithLifecycle()
    val slangMode = LocalSlangMode.current
    val isCoverScreen = LocalConfiguration.current.screenHeightDp < 480
    val isEditingHistory = uiState.isEditingHistory

    var showAddExerciseSheet by remember { mutableStateOf(false) }
    var swappingLog by remember { mutableStateOf<ActiveExerciseLog?>(null) }
    var showSupersetDialog by remember { mutableStateOf(false) }
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var templateSavedMessage by remember { mutableStateOf<String?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    // Изолированное состояние для режима «Задним числом» / редактирования истории
    var isRetroactive by remember { mutableStateOf(false) }
    var retroStartMillis by remember {
        mutableLongStateOf(System.currentTimeMillis() - 60L * 60_000L)
    }
    var retroDurationText by remember { mutableStateOf("60") }
    var finishNotes by remember { mutableStateOf<String?>(null) }
    var historyEditInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.details?.session?.id, isEditingHistory) {
        val session = uiState.details?.session ?: return@LaunchedEffect
        if (isEditingHistory && !historyEditInitialized) {
            isRetroactive = true
            retroStartMillis = session.startedAt
            val end = session.finishedAt ?: (session.startedAt + 60L * 60_000L)
            val savedMins = ((end - session.startedAt) / 60_000L).toInt().coerceIn(1, 600)
            retroDurationText = savedMins.toString()
            finishNotes = session.notes
            historyEditInitialized = true
        }
    }

    var plateCalcTargetSet by remember { mutableStateOf<SetEntry?>(null) }

    if (isCoverScreen) {
        CoverScreenWorkoutContent(
            uiState = uiState,
            slangMode = slangMode,
            onUpdateSet = viewModel::updateSetValues,
            onToggleComplete = viewModel::toggleSetCompleted,
            onAddSet = viewModel::addSetCopyPrevious,
            onAdjustTimer = viewModel::adjustRestTimer,
            onSkipTimer = viewModel::skipRestTimer,
            onHapticTick = onHapticTick
        )
        return
    }

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Bar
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
                        contentDescription = "Свернуть тренировку",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.details?.session?.name ?: "Тренировка",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitleText = if (isEditingHistory) {
                        val sDate = uiState.details?.session?.startedAt?.let {
                            SimpleDateFormat("dd MMM, HH:mm", Locale("ru")).format(Date(it))
                        }.orEmpty()
                        "Редактирование • $sDate"
                    } else {
                        "${formatDuration(uiState.elapsedSec)} • ${uiState.completedSetsCount}/${uiState.totalSetsCount} подх."
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = {
                        onHapticClick()
                        if (finishNotes == null) {
                            finishNotes = uiState.details?.session?.notes.orEmpty()
                        }
                        showFinishDialog = true
                    },
                    shape = RoundedCornerShape(HardbasychRadii.Button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = if (isEditingHistory) "Сохранить" else "Завершить",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Smart Rest Timer Banner (pinned when active)
            if (uiState.restTimer.isRunning && !isEditingHistory) {
                RestTimerBar(
                    timerState = uiState.restTimer,
                    onAdjust = viewModel::adjustRestTimer,
                    onSkip = viewModel::skipRestTimer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            templateSavedMessage?.let { msg ->
                GlassCard(
                    elevated = true,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { templateSavedMessage = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Закрыть",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            val logs = uiState.details?.exerciseLogs.orEmpty()

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(
                    items = logs,
                    key = { _, item -> item.id }
                ) { index, log ->
                    val ghostSets = uiState.ghostSetsByExerciseId[log.exercise.id].orEmpty()
                    ActiveExerciseCard(
                        index = index,
                        totalCount = logs.size,
                        log = log,
                        slangMode = slangMode,
                        ghostSets = ghostSets,
                        prBadgesBySetId = uiState.prBadgesBySetId,
                        onMoveUp = { viewModel.moveExercise(index, index - 1) },
                        onMoveDown = { viewModel.moveExercise(index, index + 1) },
                        onSwapExercise = {
                            onHapticClick()
                            swappingLog = log
                        },
                        onUpdateSet = viewModel::updateSetValues,
                        onCycleSetType = viewModel::cycleSetType,
                        onToggleComplete = { set, ghost ->
                            viewModel.toggleSetCompleted(log.exercise.id, set, ghost)
                        },
                        onApplyGhostOverload = viewModel::applyGhostOverload,
                        onOpenPlateCalc = { set ->
                            onHapticClick()
                            plateCalcTargetSet = set
                        },
                        onAddSet = { viewModel.addSetCopyPrevious(log.id) },
                        onDeleteSet = { setId -> viewModel.deleteSet(setId, log.id) },
                        onRemoveExercise = {
                            onHapticTick()
                            viewModel.removeExercise(log.id)
                        },
                        onUngroupSuperset = { viewModel.ungroupSuperset(log.id) }
                    )
                }

                // Controls: Add exercise, Group Superset, Save as Template
                item(key = "workout_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                onHapticClick()
                                showAddExerciseSheet = true
                            },
                            shape = RoundedCornerShape(HardbasychRadii.Button),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Добавить упражнение",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (logs.size >= 2) {
                            OutlinedButton(
                                onClick = {
                                    onHapticClick()
                                    showSupersetDialog = true
                                },
                                shape = RoundedCornerShape(HardbasychRadii.Button),
                                border = BorderStroke(1.dp, AccentTertiary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    tint = AccentTertiary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Связать в суперсет (2–3 упр.)",
                                    color = AccentTertiary
                                )
                            }
                        }

                        if (logs.isNotEmpty() && pools.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    onHapticClick()
                                    showSaveTemplateDialog = true
                                },
                                shape = RoundedCornerShape(HardbasychRadii.Button),
                                border = BorderStroke(1.dp, GlassBorderLight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Сохранить как шаблон",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (!isEditingHistory) {
                            TextButton(
                                onClick = {
                                    onHapticTick()
                                    showDiscardDialog = true
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Отменить тренировку",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Plate Calculator Quick Bottom Sheet
    plateCalcTargetSet?.let { targetSet ->
        ModalBottomSheet(
            onDismissRequest = { plateCalcTargetSet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceDark
        ) {
            PlateCalculatorSheetContent(
                initialWeightKg = targetSet.weight,
                onApplyWeight = { newWeight ->
                    viewModel.updateSetValues(targetSet.copy(weight = newWeight))
                    plateCalcTargetSet = null
                },
                onHapticTick = onHapticTick,
                onHapticConfirm = onHapticClick
            )
        }
    }

    // Add Exercise Bottom Sheet
    if (showAddExerciseSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddExerciseSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceDark
        ) {
            WorkoutExercisePickerSheet(
                title = "Добавить в тренировку",
                subtitle = null,
                exercises = allExercises,
                initialMuscleFilter = null,
                excludedExerciseId = null,
                onSelect = { exercise ->
                    onHapticClick()
                    viewModel.addExercise(exercise.id)
                    showAddExerciseSheet = false
                },
                onHapticTick = onHapticTick
            )
        }
    }

    // Swap Exercise Bottom Sheet (analogs shown first, search works across ALL exercises!)
    swappingLog?.let { targetLog ->
        ModalBottomSheet(
            onDismissRequest = { swappingLog = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceDark
        ) {
            WorkoutExercisePickerSheet(
                title = "Заменить упражнение",
                subtitle = "Вместо: ${targetLog.exercise.displayTitle(slangMode)} (поиск идёт по всей базе)",
                exercises = allExercises,
                initialMuscleFilter = targetLog.exercise.primaryMuscle,
                excludedExerciseId = targetLog.exercise.id,
                onSelect = { replacement ->
                    viewModel.swapExercise(targetLog.id, replacement.id)
                    swappingLog = null
                },
                onHapticTick = onHapticTick
            )
        }
    }

    // Save Current Workout as Template Dialog
    if (showSaveTemplateDialog && pools.isNotEmpty()) {
        SaveAsTemplateDialog(
            pools = pools,
            initialName = uiState.details?.session?.name.orEmpty(),
            onDismiss = { showSaveTemplateDialog = false },
            onSave = { poolId, templateName ->
                showSaveTemplateDialog = false
                viewModel.saveAsTemplate(poolId, templateName) {
                    val poolName = pools.firstOrNull { it.id == poolId }?.name.orEmpty()
                    templateSavedMessage = "Шаблон «$templateName» сохранён в пул «$poolName»"
                }
            },
            onHapticTick = onHapticTick
        )
    }

    // Superset Dialog
    if (showSupersetDialog) {
        val logs = uiState.details?.exerciseLogs.orEmpty()
        SupersetSelectionDialog(
            logs = logs,
            onDismiss = { showSupersetDialog = false },
            onConfirm = { selectedIds ->
                showSupersetDialog = false
                viewModel.groupAsSuperset(selectedIds)
            }
        )
    }

    // Finish Workout Dialog
    if (showFinishDialog) {
        val realSessionStart = uiState.details?.session?.startedAt ?: System.currentTimeMillis()
        val realStartLabel = remember(realSessionStart) {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("ru")).format(Date(realSessionStart))
        }

        val parsedRetroMins = retroDurationText.toIntOrNull()?.coerceIn(1, 600) ?: 60
        val retroEndMillis = retroStartMillis + parsedRetroMins * 60_000L

        val retroDateLabel = remember(retroStartMillis) {
            SimpleDateFormat("dd MMM yyyy", Locale("ru")).format(Date(retroStartMillis))
        }
        val retroStartTimeLabel = remember(retroStartMillis) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(retroStartMillis))
        }
        val retroEndTimeLabel = remember(retroEndMillis) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(retroEndMillis))
        }

        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = SurfaceDark,
            title = { Text(if (isEditingHistory) "Сохранить изменения?" else "Завершить тренировку?") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isRetroactive) {
                        Text(
                            text = "Начало: $realStartLabel\nДлительность: ${formatDuration(uiState.elapsedSec)}\nВыполнено подходов: ${uiState.completedSetsCount} из ${uiState.totalSetsCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Выполнено подходов: ${uiState.completedSetsCount} из ${uiState.totalSetsCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Retroactive Mode Toggle (always on when editing past history)
                    if (!isEditingHistory) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Задним числом",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = isRetroactive,
                                onCheckedChange = {
                                    onHapticTick()
                                    isRetroactive = it
                                }
                            )
                        }
                    }

                    if (isRetroactive) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(HardbasychRadii.Chip),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Дата: $retroDateLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showStartTimePicker = true },
                                shape = RoundedCornerShape(HardbasychRadii.Chip),
                                border = BorderStroke(1.dp, GlassBorderLight),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Начало: $retroStartTimeLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            OutlinedButton(
                                onClick = { showEndTimePicker = true },
                                shape = RoundedCornerShape(HardbasychRadii.Chip),
                                border = BorderStroke(1.dp, GlassBorderLight),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Конец: $retroEndTimeLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        OutlinedTextField(
                            value = retroDurationText,
                            onValueChange = { raw ->
                                if (raw.isEmpty() || raw.matches(Regex("^\\d{0,3}$"))) {
                                    retroDurationText = raw
                                }
                            },
                            label = { Text("Длительность (мин)") },
                            placeholder = { Text("60") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(HardbasychRadii.Input),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGlassElevated,
                                unfocusedContainerColor = SurfaceGlassElevated,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = GlassBorderLight
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = finishNotes.orEmpty(),
                        onValueChange = { finishNotes = it },
                        label = { Text("Заметка к тренировке") },
                        placeholder = { Text("Самочувствие, темп, акценты...") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(HardbasychRadii.Input),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceGlassElevated,
                            unfocusedContainerColor = SurfaceGlassElevated,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = GlassBorderLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                        val notesToSave = finishNotes.orEmpty()
                        if (isRetroactive) {
                            viewModel.finishWorkout(
                                notes = notesToSave,
                                overrideStartedAt = retroStartMillis,
                                durationMinutes = parsedRetroMins,
                                onFinished = onWorkoutFinished
                            )
                        } else {
                            viewModel.finishWorkout(
                                notes = notesToSave,
                                overrideStartedAt = null,
                                durationMinutes = null,
                                onFinished = onWorkoutFinished
                            )
                        }
                    }
                ) {
                    Text("Сохранить и выйти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Продолжить")
                }
            }
        )
    }

    // Retroactive Date Picker Dialog (modifies ONLY retroStartMillis)
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = retroStartMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            val zone = ZoneId.systemDefault()
                            val pickedDate = Instant.ofEpochMilli(pickedUtcMillis).atZone(ZoneOffset.UTC).toLocalDate()
                            val preservedTime = Instant.ofEpochMilli(retroStartMillis).atZone(zone).toLocalTime()
                            retroStartMillis = pickedDate.atTime(preservedTime).atZone(zone).toInstant().toEpochMilli()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Retroactive Start Time Picker Dialog (modifies ONLY retroStartMillis)
    if (showStartTimePicker) {
        val zone = ZoneId.systemDefault()
        val startZdt = Instant.ofEpochMilli(retroStartMillis).atZone(zone)
        val timePickerState = rememberTimePickerState(
            initialHour = startZdt.hour,
            initialMinute = startZdt.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            containerColor = SurfaceDark,
            title = { Text("Время начала") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        retroStartMillis = startZdt.toLocalDate()
                            .atTime(timePickerState.hour, timePickerState.minute)
                            .atZone(zone)
                            .toInstant()
                            .toEpochMilli()
                        showStartTimePicker = false
                    }
                ) {
                    Text("Готово")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Retroactive End Time Picker Dialog (modifies ONLY retroDurationText)
    if (showEndTimePicker) {
        val zone = ZoneId.systemDefault()
        val curMins = retroDurationText.toIntOrNull()?.coerceIn(1, 600) ?: 60
        val endZdt = Instant.ofEpochMilli(retroStartMillis + curMins * 60_000L).atZone(zone)
        val timePickerState = rememberTimePickerState(
            initialHour = endZdt.hour,
            initialMinute = endZdt.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            containerColor = SurfaceDark,
            title = { Text("Время окончания") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val startZdt = Instant.ofEpochMilli(retroStartMillis).atZone(zone)
                        var candidateEnd = startZdt.toLocalDate()
                            .atTime(timePickerState.hour, timePickerState.minute)
                            .atZone(zone)
                            .toInstant()
                            .toEpochMilli()
                        if (candidateEnd <= retroStartMillis) {
                            candidateEnd += 24L * 60 * 60 * 1000
                        }
                        val newDurationMins = ((candidateEnd - retroStartMillis) / 60_000L)
                            .toInt()
                            .coerceIn(1, 600)
                        retroDurationText = newDurationMins.toString()
                        showEndTimePicker = false
                    }
                ) {
                    Text("Готово")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Discard Dialog
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Отменить тренировку?") },
            text = { Text("Все записанные подходы этой сессии будут удалены без сохранения.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardWorkout(onDiscarded = onWorkoutFinished)
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Остаться")
                }
            }
        )
    }
}

@Composable
private fun RestTimerBar(
    timerState: RestTimerState,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(20.dp) }
    val progress = if (timerState.totalSec > 0) {
        (timerState.remainingSec.toFloat() / timerState.totalSec.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceGlassElevated)
            .border(1.dp, AccentSky.copy(alpha = 0.55f), shape)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = AccentSky,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Отдых ${formatDuration(timerState.remainingSec.toLong())}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TimerChipButton(label = "-15с", onClick = { onAdjust(-15) })
                TimerChipButton(label = "+15с", onClick = { onAdjust(15) })
                TimerChipButton(label = "Скип", accent = true, onClick = onSkip)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            color = AccentSky,
            trackColor = Color.White.copy(alpha = 0.1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

@Composable
private fun TimerChipButton(
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (accent) AccentSky.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f)
    val color = if (accent) AccentSky else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    index: Int,
    totalCount: Int,
    log: ActiveExerciseLog,
    slangMode: Boolean,
    ghostSets: List<SetEntry>,
    prBadgesBySetId: Map<Long, String>,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onSwapExercise: () -> Unit,
    onUpdateSet: (SetEntry) -> Unit,
    onCycleSetType: (SetEntry) -> Unit,
    onToggleComplete: (SetEntry, SetEntry?) -> Unit,
    onApplyGhostOverload: (SetEntry, SetEntry, Float, Int) -> Unit,
    onOpenPlateCalc: (SetEntry) -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (Long) -> Unit,
    onRemoveExercise: () -> Unit,
    onUngroupSuperset: () -> Unit
) {
    val supersetColor = log.supersetGroupId?.let { groupId ->
        SupersetColors[(groupId - 1).mod(SupersetColors.size)]
    }
    val shape = remember { RoundedCornerShape(HardbasychRadii.Card) }
    val borderBrush = remember(supersetColor) {
        if (supersetColor != null) {
            Brush.linearGradient(listOf(supersetColor, supersetColor.copy(alpha = 0.35f)))
        } else {
            Brush.linearGradient(listOf(GlassBorderLight, GlassBorderSubtle))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceGlass)
            .border(if (supersetColor != null) 1.5.dp else 1.dp, borderBrush, shape)
            .padding(14.dp)
    ) {
        // Superset header badge
        if (supersetColor != null && log.supersetGroupId != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(supersetColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = supersetColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Суперсет #${log.supersetGroupId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = supersetColor
                    )
                }

                IconButton(
                    onClick = onUngroupSuperset,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LinkOff,
                        contentDescription = "Убрать из суперсета",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Exercise Title Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.exercise.displayTitle(slangMode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                log.exercise.subtitleName(slangMode)?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (totalCount > 1) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = index > 0,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Выше",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = index < totalCount - 1,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Ниже",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onSwapExercise,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Заменить упражнение",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (log.exercise.metricType == MetricType.WEIGHT_REPS) {
                    val targetSetForCalc = log.sets.firstOrNull { !it.isCompleted } ?: log.sets.lastOrNull()
                    if (targetSetForCalc != null) {
                        IconButton(
                            onClick = { onOpenPlateCalc(targetSetForCalc) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = "Калькулятор блинов",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onRemoveExercise,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Убрать упражнение",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Previous workout summary & Progressive Overload micro-buttons (+2.5 кг / +1 повт.)
        if (ghostSets.isNotEmpty()) {
            val ghostSummary = remember(ghostSets, log.exercise.metricType) {
                ghostSets.joinToString(" • ") { g ->
                    when (log.exercise.metricType) {
                        MetricType.WEIGHT_REPS -> "${formatFloat(g.weight).ifEmpty { "—" }}×${g.reps ?: "—"}"
                        MetricType.REPS_ONLY -> {
                            val extra = g.weight?.let { w ->
                                if (w != 0f) " (${if (w > 0) "+" else ""}${formatFloat(w)}кг)" else ""
                            }.orEmpty()
                            "${g.reps ?: "—"}$extra"
                        }
                        MetricType.TIME -> "${g.durationSec ?: "—"}с"
                        MetricType.DISTANCE_TIME -> "${formatFloat(g.distance).ifEmpty { "—" }}км"
                        MetricType.LAPS_TIME -> "${g.laps ?: "—"}кр"
                        MetricType.CUSTOM -> formatFloat(g.weight).ifEmpty { "—" }
                    }
                }
            }

            val nextPendingIdx = log.sets.indexOfFirst { !it.isCompleted }
            val targetSet = log.sets.getOrNull(nextPendingIdx)
            val targetGhost = ghostSets.getOrNull(nextPendingIdx) ?: ghostSets.lastOrNull()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Прошлый раз: $ghostSummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (targetSet != null && targetGhost != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (log.exercise.metricType == MetricType.WEIGHT_REPS) {
                            TimerChipButton(
                                label = "+2.5 кг",
                                accent = true,
                                onClick = { onApplyGhostOverload(targetSet, targetGhost, 2.5f, 0) }
                            )
                        }
                        if (log.exercise.metricType == MetricType.WEIGHT_REPS ||
                            log.exercise.metricType == MetricType.REPS_ONLY
                        ) {
                            TimerChipButton(
                                label = "+1 повт.",
                                accent = true,
                                onClick = { onApplyGhostOverload(targetSet, targetGhost, 0f, 1) }
                            )
                        }
                    }
                }
            }
        }

        // Column headers for the selected MetricType
        MetricHeaderRow(
            metricType = log.exercise.metricType,
            customUnitName = log.exercise.customUnitName
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Set Rows
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            log.sets.forEachIndexed { idx, setEntry ->
                val ghostHint = ghostSets.getOrNull(idx)
                val prBadge = prBadgesBySetId[setEntry.id]
                SetEntryRow(
                    setEntry = setEntry,
                    metricType = log.exercise.metricType,
                    ghostHint = ghostHint,
                    prBadge = prBadge,
                    canDelete = log.sets.size > 1,
                    onUpdateSet = onUpdateSet,
                    onCycleSetType = { onCycleSetType(setEntry) },
                    onToggleComplete = { onToggleComplete(setEntry, ghostHint) },
                    onDelete = { onDeleteSet(setEntry.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // "+ Подход" (copies previous set values)
        OutlinedButton(
            onClick = onAddSet,
            shape = RoundedCornerShape(HardbasychRadii.Chip),
            border = BorderStroke(1.dp, GlassBorderLight),
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+ Подход",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun MetricHeaderRow(
    metricType: MetricType,
    customUnitName: String?
) {
    val labelStyle = MaterialTheme.typography.labelSmall
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "#",
            style = labelStyle,
            color = labelColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(34.dp)
        )
        when (metricType) {
            MetricType.WEIGHT_REPS -> {
                Text("Вес (кг)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text("Повторы", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            MetricType.REPS_ONLY -> {
                Text("± кг (доп.)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(0.85f))
                Text("Повторы", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            MetricType.TIME -> {
                Text("Время (сек)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            MetricType.DISTANCE_TIME -> {
                Text("Дист. (км)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text("Время (сек)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            MetricType.LAPS_TIME -> {
                Text("Круги", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text("Время (сек)", style = labelStyle, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            MetricType.CUSTOM -> {
                Text(
                    text = customUnitName?.takeIf { it.isNotBlank() } ?: "Значение",
                    style = labelStyle,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.width(42.dp))
    }
}

@Composable
private fun SetEntryRow(
    setEntry: SetEntry,
    metricType: MetricType,
    ghostHint: SetEntry?,
    prBadge: String? = null,
    canDelete: Boolean,
    onUpdateSet: (SetEntry) -> Unit,
    onCycleSetType: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val prGold = Color(0xFFFACC15)
    val rowBg = when {
        prBadge != null -> prGold.copy(alpha = 0.14f)
        setEntry.isCompleted -> SuccessGreen.copy(alpha = 0.12f)
        else -> Color.White.copy(alpha = 0.03f)
    }
    val rowShape = remember { RoundedCornerShape(14.dp) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(rowBg)
            .let {
                if (prBadge != null) it.border(1.dp, prGold.copy(alpha = 0.65f), rowShape)
                else it
            }
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        if (prBadge != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = prGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = prBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = prGold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        // Set Number / SetType badge
        val badgeText = when (setEntry.setType) {
            SetType.NORMAL -> "${setEntry.setNumber}"
            SetType.WARMUP -> "Р"
            SetType.DROP -> "Д"
            SetType.FAILURE -> "О"
        }
        val badgeColor = when (setEntry.setType) {
            SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
            SetType.WARMUP -> Color(0xFFFACC15)
            SetType.DROP -> AccentSecondary
            SetType.FAILURE -> MaterialTheme.colorScheme.error
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.07f))
                .clickable(onClick = onCycleSetType),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelLarge,
                color = badgeColor
            )
        }

        // Metric-specific input fields with Ghost Mode placeholders
        when (metricType) {
            MetricType.WEIGHT_REPS -> {
                FloatMetricInput(
                    setId = setEntry.id,
                    value = setEntry.weight,
                    ghostValue = ghostHint?.weight,
                    onValueChange = { onUpdateSet(setEntry.copy(weight = it)) },
                    modifier = Modifier.weight(1f)
                )
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.reps,
                    ghostValue = ghostHint?.reps,
                    onValueChange = { onUpdateSet(setEntry.copy(reps = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            MetricType.REPS_ONLY -> {
                SignedFloatMetricInput(
                    setId = setEntry.id,
                    value = setEntry.weight,
                    ghostValue = ghostHint?.weight,
                    onValueChange = { onUpdateSet(setEntry.copy(weight = it)) },
                    modifier = Modifier.weight(0.85f)
                )
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.reps,
                    ghostValue = ghostHint?.reps,
                    onValueChange = { onUpdateSet(setEntry.copy(reps = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            MetricType.TIME -> {
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.durationSec,
                    ghostValue = ghostHint?.durationSec,
                    onValueChange = { onUpdateSet(setEntry.copy(durationSec = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            MetricType.DISTANCE_TIME -> {
                FloatMetricInput(
                    setId = setEntry.id,
                    value = setEntry.distance,
                    ghostValue = ghostHint?.distance,
                    onValueChange = { onUpdateSet(setEntry.copy(distance = it)) },
                    modifier = Modifier.weight(1f)
                )
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.durationSec,
                    ghostValue = ghostHint?.durationSec,
                    onValueChange = { onUpdateSet(setEntry.copy(durationSec = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            MetricType.LAPS_TIME -> {
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.laps,
                    ghostValue = ghostHint?.laps,
                    onValueChange = { onUpdateSet(setEntry.copy(laps = it)) },
                    modifier = Modifier.weight(1f)
                )
                IntMetricInput(
                    setId = setEntry.id,
                    value = setEntry.durationSec,
                    ghostValue = ghostHint?.durationSec,
                    onValueChange = { onUpdateSet(setEntry.copy(durationSec = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            MetricType.CUSTOM -> {
                FloatMetricInput(
                    setId = setEntry.id,
                    value = setEntry.weight,
                    ghostValue = ghostHint?.weight,
                    onValueChange = { onUpdateSet(setEntry.copy(weight = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Complete Set Check Button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (setEntry.isCompleted) SuccessGreen else Color.White.copy(alpha = 0.08f)
                )
                .clickable(onClick = onToggleComplete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Выполнено",
                tint = if (setEntry.isCompleted) Color(0xFF090D16) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        if (canDelete) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Удалить подход",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        }
    }
}

/**
 * Компактный режим для внешнего экрана раскладушек (Cover Screen / Flip, height < 480dp):
 * скрывает лишнюю шапку и навигацию, оставляя только текущее упражнение, ввод,
 * кнопку завершения подхода и таймер отдыха.
 */
@Composable
private fun CoverScreenWorkoutContent(
    uiState: ActiveWorkoutUiState,
    slangMode: Boolean,
    onUpdateSet: (SetEntry) -> Unit,
    onToggleComplete: (Long, SetEntry, SetEntry?) -> Unit,
    onAddSet: (Long) -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onSkipTimer: () -> Unit,
    onHapticTick: () -> Unit
) {
    val logs = uiState.details?.exerciseLogs.orEmpty()
    var currentIndex by remember { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, (logs.size - 1).coerceAtLeast(0))
    val currentLog = logs.getOrNull(safeIndex)

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Compact rest timer if active
            if (uiState.restTimer.isRunning) {
                RestTimerBar(
                    timerState = uiState.restTimer,
                    onAdjust = onAdjustTimer,
                    onSkip = onSkipTimer
                )
            }

            if (currentLog == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нет упражнений в тренировке",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val activeSetIndex = currentLog.sets.indexOfFirst { !it.isCompleted }
                    .let { if (it == -1) (currentLog.sets.size - 1).coerceAtLeast(0) else it }
                val activeSet = currentLog.sets.getOrNull(activeSetIndex)
                val ghostSets = uiState.ghostSetsByExerciseId[currentLog.exercise.id].orEmpty()
                val ghostHint = ghostSets.getOrNull(activeSetIndex)

                // Exercise switcher row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onHapticTick()
                            if (safeIndex > 0) currentIndex = safeIndex - 1
                        },
                        enabled = safeIndex > 0,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Предыдущее"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentLog.exercise.displayTitle(slangMode),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Упр. ${safeIndex + 1}/${logs.size} • Подх. ${activeSet?.setNumber ?: 1}/${currentLog.sets.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = {
                            onHapticTick()
                            if (safeIndex < logs.lastIndex) currentIndex = safeIndex + 1
                        },
                        enabled = safeIndex < logs.lastIndex,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Следующее"
                        )
                    }
                }

                // Compact Set Input + Big Done Button
                if (activeSet != null) {
                    SetEntryRow(
                        setEntry = activeSet,
                        metricType = currentLog.exercise.metricType,
                        ghostHint = ghostHint,
                        prBadge = uiState.prBadgesBySetId[activeSet.id],
                        canDelete = false,
                        onUpdateSet = onUpdateSet,
                        onCycleSetType = {},
                        onToggleComplete = {
                            onToggleComplete(currentLog.exercise.id, activeSet, ghostHint)
                        },
                        onDelete = {}
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAddSet(currentLog.id) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GlassBorderLight),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+ Подход", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                onToggleComplete(currentLog.exercise.id, activeSet, ghostHint)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SuccessGreen,
                                contentColor = Color(0xFF090D16)
                            ),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeSet.isCompleted) "Готово ✓" else "Выполнить",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignedFloatMetricInput(
    setId: Long,
    value: Float?,
    ghostValue: Float?,
    onValueChange: (Float?) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(setId) { mutableStateOf(formatFloat(value)) }

    LaunchedEffect(value) {
        val localParsed = text.replace(',', '.').toFloatOrNull()
        if (localParsed != value) {
            text = formatFloat(value)
        }
    }

    CompactGlassNumberField(
        text = text,
        placeholder = ghostValue?.let(::formatFloat) ?: "0",
        keyboardType = KeyboardType.Text,
        onTextChange = { raw ->
            val sanitized = raw.replace(',', '.')
            if (sanitized.isEmpty() || sanitized == "-" || sanitized.matches(Regex("^-?\\d{0,3}(\\.\\d{0,1})?$"))) {
                text = sanitized
                onValueChange(sanitized.toFloatOrNull())
            }
        },
        modifier = modifier
    )
}

@Composable
private fun FloatMetricInput(
    setId: Long,
    value: Float?,
    ghostValue: Float?,
    onValueChange: (Float?) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(setId) { mutableStateOf(formatFloat(value)) }

    LaunchedEffect(value) {
        val localParsed = text.replace(',', '.').toFloatOrNull()
        if (localParsed != value) {
            text = formatFloat(value)
        }
    }

    CompactGlassNumberField(
        text = text,
        placeholder = ghostValue?.let(::formatFloat) ?: "—",
        keyboardType = KeyboardType.Decimal,
        onTextChange = { raw ->
            val sanitized = raw.replace(',', '.')
            if (sanitized.isEmpty() || sanitized.matches(Regex("^\\d{0,4}(\\.\\d{0,2})?$"))) {
                text = sanitized
                onValueChange(sanitized.toFloatOrNull())
            }
        },
        modifier = modifier
    )
}

@Composable
private fun IntMetricInput(
    setId: Long,
    value: Int?,
    ghostValue: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(setId) { mutableStateOf(value?.toString().orEmpty()) }

    LaunchedEffect(value) {
        val localParsed = text.toIntOrNull()
        if (localParsed != value) {
            text = value?.toString().orEmpty()
        }
    }

    CompactGlassNumberField(
        text = text,
        placeholder = ghostValue?.toString() ?: "—",
        keyboardType = KeyboardType.Number,
        onTextChange = { raw ->
            if (raw.isEmpty() || raw.matches(Regex("^\\d{0,5}$"))) {
                text = raw
                onValueChange(raw.toIntOrNull())
            }
        },
        modifier = modifier
    )
}

@Composable
private fun CompactGlassNumberField(
    text: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(12.dp) }
    val textColor = MaterialTheme.colorScheme.onSurface
    val ghostColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(SurfaceGlassElevated)
            .border(1.dp, GlassBorderSubtle, shape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (text.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = ghostColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = textColor,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SupersetSelectionDialog(
    logs: List<ActiveExerciseLog>,
    onDismiss: () -> Unit,
    onConfirm: (List<Long>) -> Unit
) {
    val slangMode = LocalSlangMode.current
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Объединить в суперсет") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Выбери 2 или 3 упражнения, чтобы выполнять их подряд без отдыха.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                logs.forEach { log ->
                    val checked = log.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedIds = when {
                                    checked -> selectedIds - log.id
                                    selectedIds.size < 3 -> selectedIds + log.id
                                    else -> selectedIds
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds = when {
                                    !isChecked -> selectedIds - log.id
                                    selectedIds.size < 3 -> selectedIds + log.id
                                    else -> selectedIds
                                }
                            }
                        )
                        Text(
                            text = log.exercise.displayTitle(slangMode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedIds.size in 2..3,
                onClick = { onConfirm(selectedIds.toList()) }
            ) {
                Text("Связать (${selectedIds.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun SaveAsTemplateDialog(
    pools: List<WorkoutPool>,
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (poolId: Long, templateName: String) -> Unit,
    onHapticTick: () -> Unit
) {
    var templateName by remember(initialName) { mutableStateOf(initialName) }
    var selectedPoolId by remember(pools) { mutableLongStateOf(pools.first().id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Сохранить как шаблон") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = templateName,
                    onValueChange = { templateName = it },
                    label = { Text("Название шаблона") },
                    singleLine = true,
                    shape = RoundedCornerShape(HardbasychRadii.Input),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceGlassElevated,
                        unfocusedContainerColor = SurfaceGlassElevated,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = GlassBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Выберите пул",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pools, key = { it.id }) { pool ->
                        GlassFilterChip(
                            label = pool.name,
                            selected = selectedPoolId == pool.id,
                            onClick = {
                                onHapticTick()
                                selectedPoolId = pool.id
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val finalName = templateName.trim().ifEmpty { "Новый шаблон" }
                    onSave(selectedPoolId, finalName)
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun WorkoutExercisePickerSheet(
    title: String,
    subtitle: String?,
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
            // При вводе текста поиск идёт по ВСЕЙ базе упражнений, а не только по фильтру мышц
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
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            GlassSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Поиск по всей базе: жим, тяга, планка..."
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "all") {
                GlassFilterChip(
                    label = "Все",
                    selected = selectedMuscle == null,
                    onClick = {
                        onHapticTick()
                        selectedMuscle = null
                    }
                )
            }
            items(MuscleGroup.entries, key = { it.name }) { muscle ->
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

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.id }) { exercise ->
                GlassCard(
                    onClick = { onSelect(exercise) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = exercise.displayTitle(slangMode),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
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

private fun formatFloat(value: Float?): String {
    if (value == null) return ""
    return if (value % 1f == 0f) value.toInt().toString() else value.toString()
}

private fun formatDuration(totalSec: Long): String {
    val hours = totalSec / 3600
    val minutes = (totalSec % 3600) / 60
    val seconds = totalSec % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
