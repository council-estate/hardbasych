package com.hardbasych.app.feature.pools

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.WorkoutTemplateDetails
import com.hardbasych.app.ui.components.GlassTagBadge
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.AccentSky
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.GlassBorderSubtle
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalSlangMode
import com.hardbasych.app.ui.theme.SurfaceDark
import com.hardbasych.app.ui.theme.SurfaceGlass
import com.hardbasych.app.ui.theme.SurfaceGlassElevated
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun PoolDetailScreen(
    onBackClick: () -> Unit,
    onCreateTemplateClick: (Long) -> Unit,
    onEditTemplateClick: (poolId: Long, templateId: Long) -> Unit,
    onStartWorkout: (sessionId: Long) -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    onHapticConfirm: () -> Unit,
    viewModel: PoolDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val poolAccent = remember(uiState.pool?.colorHex) {
        uiState.pool?.colorHex?.let(::parsePoolColor) ?: AccentSky
    }
    var deletingTemplate by remember { mutableStateOf<WorkoutTemplateDetails?>(null) }

    HardbasychBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        onHapticClick()
                        onCreateTemplateClick(viewModel.poolId)
                    },
                    shape = RoundedCornerShape(HardbasychRadii.Fab),
                    containerColor = poolAccent,
                    contentColor = Color(0xFF090D16),
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Создать шаблон тренировки"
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
                            contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(poolAccent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.pool?.name ?: "Пул тренировок",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Вариантов тренировок: ${uiState.templates.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!uiState.isLoading && uiState.templates.isEmpty()) {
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
                                text = "В этом пуле пока нет тренировок",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Нажми + чтобы собрать первый шаблон тренировки",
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
                            top = 8.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.templates,
                            key = { it.template.id }
                        ) { details ->
                            val isLongestAgo = details.template.id == uiState.longestAgoTemplateId
                            TemplateVariantCard(
                                details = details,
                                isLongestAgo = isLongestAgo,
                                accentColor = poolAccent,
                                onStartClick = {
                                    onHapticConfirm()
                                    viewModel.startWorkoutFromTemplate(details.template.id, onStartWorkout)
                                },
                                onEditClick = {
                                    onHapticClick()
                                    onEditTemplateClick(viewModel.poolId, details.template.id)
                                },
                                onCloneClick = {
                                    onHapticConfirm()
                                    viewModel.cloneTemplate(details.template.id) { clonedId ->
                                        onEditTemplateClick(viewModel.poolId, clonedId)
                                    }
                                },
                                onDeleteClick = {
                                    onHapticTick()
                                    deletingTemplate = details
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    deletingTemplate?.let { details ->
        AlertDialog(
            onDismissRequest = { deletingTemplate = null },
            containerColor = SurfaceDark,
            title = { Text("Удалить «${details.template.name}»?") },
            text = { Text("Шаблон тренировки будет удалён из этого пула.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingTemplate = null
                        onHapticClick()
                        viewModel.deleteTemplate(details.template.id)
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTemplate = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun TemplateVariantCard(
    details: WorkoutTemplateDetails,
    isLongestAgo: Boolean,
    accentColor: Color,
    onStartClick: () -> Unit,
    onEditClick: () -> Unit,
    onCloneClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val shape = remember { RoundedCornerShape(HardbasychRadii.Card) }
    val borderBrush = remember(isLongestAgo, accentColor) {
        if (isLongestAgo) {
            Brush.linearGradient(
                colors = listOf(accentColor, accentColor.copy(alpha = 0.35f))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(GlassBorderLight, GlassBorderSubtle)
            )
        }
    }
    val bgColor = if (isLongestAgo) SurfaceGlassElevated else SurfaceGlass

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (isLongestAgo) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            )
            .clickable(onClick = onEditClick)
            .padding(16.dp)
    ) {
        if (isLongestAgo) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (details.template.lastPerformedAt == null) {
                        "Ещё не делал • Пора выполнить"
                    } else {
                        "Дольше всего без повторения"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = details.template.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (details.template.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = details.template.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Удалить шаблон",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassTagBadge(
                text = "Упражнений: ${details.exercises.size}",
                accent = true
            )
            GlassTagBadge(
                text = formatLastPerformed(details.template.lastPerformedAt)
            )
        }

        if (details.exercises.isNotEmpty()) {
            val slangMode = LocalSlangMode.current
            Spacer(modifier = Modifier.height(10.dp))
            details.exercises.take(4).forEach { item ->
                Text(
                    text = "• ${item.exercise.displayTitle(slangMode)} (${item.defaultSetsCount} подх.)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (details.exercises.size > 4) {
                Text(
                    text = "+ ещё ${details.exercises.size - 4}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Primary Start Workout button
        Button(
            onClick = onStartClick,
            shape = RoundedCornerShape(HardbasychRadii.Button),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color(0xFF090D16)
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Начать тренировку",
                style = MaterialTheme.typography.titleSmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action row: Edit & 1-Tap Clone
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onEditClick,
                shape = RoundedCornerShape(HardbasychRadii.Button),
                border = BorderStroke(1.dp, GlassBorderLight),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Изменить", maxLines = 1)
            }

            OutlinedButton(
                onClick = onCloneClick,
                shape = RoundedCornerShape(HardbasychRadii.Button),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Клонировать",
                    color = accentColor,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatLastPerformed(timestamp: Long?): String {
    if (timestamp == null) return "Ещё не выполнялась"
    val diffDays = TimeUnit.MILLISECONDS.toDays(
        (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    )
    return when {
        diffDays == 0L -> "Сегодня"
        diffDays == 1L -> "Вчера"
        diffDays in 2L..14L -> "$diffDays дн. назад"
        else -> SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
