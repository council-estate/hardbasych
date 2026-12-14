package com.hardbasych.app.feature.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.SurfaceGlassElevated

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateExerciseScreen(
    onBackClick: () -> Unit,
    onSaved: (Long) -> Unit,
    onHapticTick: () -> Unit,
    onHapticConfirm: () -> Unit,
    viewModel: CreateExerciseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val inputShape = RoundedCornerShape(HardbasychRadii.Input)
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
                    text = "Новое упражнение",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Names & Aliases
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Название и поиск",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChange,
                        label = { Text("Официальное название *") },
                        placeholder = { Text("Например: Жим гантелей сидя") },
                        isError = uiState.nameError != null,
                        supportingText = uiState.nameError?.let { error ->
                            { Text(error) }
                        },
                        singleLine = true,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.slangName,
                        onValueChange = viewModel::onSlangNameChange,
                        label = { Text("«Пацанское» название") },
                        placeholder = { Text("Например: Жим на плечи") },
                        singleLine = true,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.aliasesText,
                        onValueChange = viewModel::onAliasesChange,
                        label = { Text("Синонимы (через запятую)") },
                        placeholder = { Text("дельты, плечи, shoulder press") },
                        singleLine = true,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Primary Muscle
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Основная группа мышц",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MuscleGroup.entries.forEach { muscle ->
                            GlassFilterChip(
                                label = muscle.labelRu,
                                selected = uiState.primaryMuscle == muscle,
                                onClick = {
                                    onHapticTick()
                                    viewModel.onPrimaryMuscleSelect(muscle)
                                }
                            )
                        }
                    }
                }

                // Secondary Muscles
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Второстепенные мышцы (опционально)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MuscleGroup.entries
                            .filter { it != uiState.primaryMuscle }
                            .forEach { muscle ->
                                GlassFilterChip(
                                    label = muscle.labelRu,
                                    selected = muscle in uiState.secondaryMuscles,
                                    onClick = {
                                        onHapticTick()
                                        viewModel.onSecondaryMuscleToggle(muscle)
                                    }
                                )
                            }
                    }
                }

                // Equipment
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Инвентарь",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipmentType.entries.forEach { equipment ->
                            GlassFilterChip(
                                label = equipment.labelRu,
                                selected = uiState.equipment == equipment,
                                onClick = {
                                    onHapticTick()
                                    viewModel.onEquipmentSelect(equipment)
                                }
                            )
                        }
                    }
                }

                // Metric Type
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Тип метрики",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricType.entries.forEach { metric ->
                            GlassFilterChip(
                                label = metric.labelRu,
                                selected = uiState.metricType == metric,
                                onClick = {
                                    onHapticTick()
                                    viewModel.onMetricTypeSelect(metric)
                                }
                            )
                        }
                    }

                    if (uiState.metricType == MetricType.CUSTOM) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uiState.customUnitName,
                            onValueChange = viewModel::onCustomUnitNameChange,
                            label = { Text("Единица измерения *") },
                            placeholder = { Text("Например: этажи, удары, ккал") },
                            isError = uiState.customUnitError != null,
                            supportingText = uiState.customUnitError?.let { error ->
                                { Text(error) }
                            },
                            singleLine = true,
                            shape = inputShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Description, Benefits, Technique
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Описание и техника (опционально)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChange,
                        label = { Text("Описание") },
                        minLines = 2,
                        maxLines = 4,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.benefits,
                        onValueChange = viewModel::onBenefitsChange,
                        label = { Text("Польза") },
                        minLines = 2,
                        maxLines = 4,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.technique,
                        onValueChange = viewModel::onTechniqueChange,
                        label = { Text("Техника выполнения") },
                        minLines = 3,
                        maxLines = 6,
                        shape = inputShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Save Button
                Button(
                    onClick = {
                        viewModel.saveExercise { id ->
                            onHapticConfirm()
                            onSaved(id)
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
                        text = if (uiState.isSaving) "Сохранение..." else "Сохранить упражнение",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
