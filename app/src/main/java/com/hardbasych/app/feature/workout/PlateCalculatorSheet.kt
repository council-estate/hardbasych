package com.hardbasych.app.feature.workout

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.SurfaceGlassElevated
import kotlin.math.roundToInt

private val StandardPlatesKg = listOf(25f, 20f, 15f, 10f, 5f, 2.5f, 1.25f)
private val BarWeightsKg = listOf(20f, 15f, 10f)

data class PlateBreakdown(
    val platesPerSide: List<Float>,
    val achievableTotalKg: Float,
    val remainderPerSideKg: Float
)

fun calculatePlates(totalWeightKg: Float, barWeightKg: Float): PlateBreakdown {
    if (totalWeightKg <= barWeightKg) {
        return PlateBreakdown(emptyList(), barWeightKg, 0f)
    }
    var remainingPerSide = (totalWeightKg - barWeightKg) / 2f
    val plates = mutableListOf<Float>()
    for (plate in StandardPlatesKg) {
        while (remainingPerSide + 0.001f >= plate) {
            plates.add(plate)
            remainingPerSide -= plate
        }
    }
    val achieved = barWeightKg + plates.sum() * 2f
    return PlateBreakdown(
        platesPerSide = plates,
        achievableTotalKg = achieved,
        remainderPerSideKg = remainingPerSide.coerceAtLeast(0f)
    )
}

private fun plateColor(weightKg: Float): Color = when (weightKg) {
    25f -> Color(0xFFEF4444)    // Красный
    20f -> Color(0xFF3B82F6)    // Синий
    15f -> Color(0xFFEAB308)    // Жёлтый
    10f -> Color(0xFF22C55E)    // Зелёный
    5f -> Color(0xFFE2E8F0)     // Белый
    2.5f -> Color(0xFF94A3B8)   // Серый
    else -> Color(0xFF7DD3FC)   // 1.25 кг
}

private fun plateHeightFraction(weightKg: Float): Float = when (weightKg) {
    25f -> 0.96f
    20f -> 0.90f
    15f -> 0.80f
    10f -> 0.70f
    5f -> 0.56f
    2.5f -> 0.46f
    else -> 0.38f
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlateCalculatorSheetContent(
    initialWeightKg: Float?,
    onApplyWeight: ((Float) -> Unit)?,
    onHapticTick: () -> Unit,
    onHapticConfirm: () -> Unit
) {
    var weightText by remember(initialWeightKg) {
        mutableStateOf(
            initialWeightKg?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() }
                ?: "60"
        )
    }
    var barWeight by remember { mutableFloatStateOf(20f) }

    val parsedWeight = weightText.replace(',', '.').toFloatOrNull() ?: barWeight
    val breakdown = remember(parsedWeight, barWeight) {
        calculatePlates(parsedWeight, barWeight)
    }
    val groupedCounts = remember(breakdown.platesPerSide) {
        breakdown.platesPerSide.groupingBy { it }.eachCount()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Калькулятор блинов",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Target weight input + quick +/- buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { raw ->
                    val clean = raw.replace(',', '.')
                    if (clean.isEmpty() || clean.matches(Regex("^\\d{0,4}(\\.\\d{0,2})?$"))) {
                        weightText = clean
                    }
                },
                label = { Text("Общий вес (кг)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(HardbasychRadii.Input),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceGlassElevated,
                    unfocusedContainerColor = SurfaceGlassElevated,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = GlassBorderLight
                ),
                modifier = Modifier.weight(1f)
            )

            QuickDeltaChip("-5") {
                onHapticTick()
                val next = (parsedWeight - 5f).coerceAtLeast(barWeight)
                weightText = formatPlateNum(next)
            }
            QuickDeltaChip("+5") {
                onHapticTick()
                val next = (parsedWeight + 5f).coerceAtMost(500f)
                weightText = formatPlateNum(next)
            }
            QuickDeltaChip("+2.5") {
                onHapticTick()
                val next = (parsedWeight + 2.5f).coerceAtMost(500f)
                weightText = formatPlateNum(next)
            }
        }

        // Bar weight selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Вес грифа",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BarWeightsKg.forEach { w ->
                    val label = when (w) {
                        20f -> "20 кг (Олимп.)"
                        15f -> "15 кг"
                        else -> "10 кг (EZ)"
                    }
                    GlassFilterChip(
                        label = label,
                        selected = barWeight == w,
                        onClick = {
                            onHapticTick()
                            barWeight = w
                        }
                    )
                }
            }
        }

        // Visual Barbell Sleeve Diagram (one side)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceGlassElevated)
                .border(1.dp, GlassBorderLight, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(84.dp)) {
                val midY = size.height / 2f
                val shaftH = 10.dp.toPx()
                val collarW = 10.dp.toPx()
                val collarH = 26.dp.toPx()

                // Bar shaft
                drawRoundRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(0f, midY - shaftH / 2f),
                    size = Size(size.width, shaftH),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // Sleeve collar
                val collarX = size.width * 0.16f
                drawRoundRect(
                    color = Color(0xFFCBD5E1),
                    topLeft = Offset(collarX, midY - collarH / 2f),
                    size = Size(collarW, collarH),
                    cornerRadius = CornerRadius(3f, 3f)
                )

                // Plates stacked on sleeve
                var cursorX = collarX + collarW + 4.dp.toPx()
                val plateW = 14.dp.toPx()
                val gap = 3.dp.toPx()
                breakdown.platesPerSide.take(12).forEach { plate ->
                    val h = size.height * plateHeightFraction(plate)
                    drawRoundRect(
                        color = plateColor(plate),
                        topLeft = Offset(cursorX, midY - h / 2f),
                        size = Size(plateW, h),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    cursorX += plateW + gap
                }
            }
        }

        // Plates per side breakdown
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "На каждую сторону (${formatPlateNum((breakdown.achievableTotalKg - barWeight) / 2f)} кг):",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (groupedCounts.isEmpty()) {
                Text(
                    text = "Пустой гриф (${formatPlateNum(barWeight)} кг)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groupedCounts.forEach { (plate, count) ->
                        val c = plateColor(plate)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.copy(alpha = 0.18f))
                                .border(1.dp, c.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${formatPlateNum(plate)} кг × $count",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (breakdown.remainderPerSideKg > 0.05f) {
                Text(
                    text = "Ближайший собираемый вес: ${formatPlateNum(breakdown.achievableTotalKg)} кг",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (onApplyWeight != null) {
            Button(
                onClick = {
                    onHapticConfirm()
                    onApplyWeight(breakdown.achievableTotalKg)
                },
                shape = RoundedCornerShape(HardbasychRadii.Button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Применить ${formatPlateNum(breakdown.achievableTotalKg)} кг",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun QuickDeltaChip(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceGlassElevated,
            contentColor = MaterialTheme.colorScheme.primary
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

private fun formatPlateNum(value: Float): String {
    val rounded = (value * 100f).roundToInt() / 100f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}
