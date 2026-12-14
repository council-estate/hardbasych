package com.hardbasych.app.feature.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.hardbasych.app.domain.model.ChartPoint
import com.hardbasych.app.domain.model.HeatmapDay
import com.hardbasych.app.domain.model.MuscleDistributionItem
import com.hardbasych.app.ui.theme.AccentSky
import com.hardbasych.app.ui.theme.AccentTertiary
import com.hardbasych.app.ui.theme.SuccessGreen
import kotlin.math.roundToInt

/**
 * Линейный график прогресса (1 или 2 серии, например Макс. вес + Расчётный 1RM).
 * Написан на чистом Compose Canvas без сторонних библиотек и шейдеров.
 */
@Composable
fun ProgressLineChart(
    points: List<ChartPoint>,
    primaryLabel: String,
    secondaryLabel: String? = null,
    unitSuffix: String = "",
    primaryColor: Color = AccentSky,
    secondaryColor: Color = AccentTertiary,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        EmptyChartPlaceholder("Нет данных за выбранный период", modifier)
        return
    }

    val allValues = buildList {
        points.forEach { pt ->
            add(pt.value)
            pt.secondaryValue?.let { add(it) }
        }
    }
    val rawMin = allValues.minOrNull() ?: 0f
    val rawMax = allValues.maxOrNull() ?: 1f
    val minVal = (rawMin * 0.9f).coerceAtLeast(0f)
    val maxVal = if (rawMax <= minVal) minVal + 1f else rawMax * 1.08f
    val range = (maxVal - minVal).coerceAtLeast(0.01f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = primaryColor, label = primaryLabel)
            if (secondaryLabel != null) {
                ChartLegendItem(color = secondaryColor, label = secondaryLabel)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Y-axis labels (max / mid / min)
            Column(
                modifier = Modifier
                    .width(46.dp)
                    .height(164.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val midVal = (maxVal + minVal) / 2f
                Text(
                    text = "${formatAxisVal(maxVal)}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${formatAxisVal(midVal)}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${formatAxisVal(minVal)}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(164.dp)
            ) {
                val padX = 12.dp.toPx()
                val padY = 10.dp.toPx()
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padY * 2).coerceAtLeast(1f)

                // Horizontal grid lines
                val gridColor = Color.White.copy(alpha = 0.08f)
                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = padY + chartH * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                fun xFor(index: Int): Float = if (points.size == 1) {
                    padX + chartW / 2f
                } else {
                    padX + chartW * (index.toFloat() / (points.size - 1).toFloat())
                }

                fun yFor(value: Float): Float {
                    val norm = ((value - minVal) / range).coerceIn(0f, 1f)
                    return padY + chartH * (1f - norm)
                }

                // Secondary series (e.g. Estimated 1RM)
                if (secondaryLabel != null) {
                    val secOffsets = points.mapIndexedNotNull { idx, pt ->
                        pt.secondaryValue?.let { Offset(xFor(idx), yFor(it)) }
                    }
                    if (secOffsets.size >= 2) {
                        val secPath = Path().apply {
                            moveTo(secOffsets.first().x, secOffsets.first().y)
                            secOffsets.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = secPath,
                            color = secondaryColor,
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    secOffsets.forEach { offset ->
                        drawCircle(
                            color = secondaryColor,
                            radius = 3.5.dp.toPx(),
                            center = offset
                        )
                    }
                }

                // Primary series with subtle vertical gradient area fill
                val priOffsets = points.mapIndexed { idx, pt ->
                    Offset(xFor(idx), yFor(pt.value))
                }
                if (priOffsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(priOffsets.first().x, priOffsets.first().y)
                        priOffsets.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(priOffsets.last().x, padY + chartH)
                        lineTo(priOffsets.first().x, padY + chartH)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.24f),
                                primaryColor.copy(alpha = 0.0f)
                            ),
                            startY = padY,
                            endY = padY + chartH
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
                priOffsets.forEach { offset ->
                    drawCircle(
                        color = primaryColor,
                        radius = 4.dp.toPx(),
                        center = offset
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-axis date labels (start / middle / end)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .paddingStart52(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (points.size >= 3) {
                Text(
                    text = points[points.size / 2].label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (points.size >= 2) {
                Text(
                    text = points.last().label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Столбчатый график (тоннаж за тренировку, суммарные повторы, дистанция/время).
 */
@Composable
fun ProgressBarChart(
    points: List<ChartPoint>,
    unitSuffix: String = "",
    barColor: Color = SuccessGreen,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        EmptyChartPlaceholder("Нет данных за выбранный период", modifier)
        return
    }

    val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f) * 1.1f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(46.dp)
                    .height(148.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatAxisVal(maxVal)}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${formatAxisVal(maxVal / 2f)}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(148.dp)
            ) {
                val padX = 8.dp.toPx()
                val padY = 8.dp.toPx()
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padY * 2).coerceAtLeast(1f)

                val gridColor = Color.White.copy(alpha = 0.08f)
                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = padY + chartH * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val slotW = chartW / points.size.toFloat()
                val barW = (slotW * 0.62f).coerceIn(6.dp.toPx(), 28.dp.toPx())
                val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                points.forEachIndexed { idx, pt ->
                    val barH = ((pt.value / maxVal).coerceIn(0f, 1f) * chartH).coerceAtLeast(3.dp.toPx())
                    val left = padX + idx * slotW + (slotW - barW) / 2f
                    val top = padY + chartH - barH

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(barColor, barColor.copy(alpha = 0.4f)),
                            startY = top,
                            endY = padY + chartH
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = radius
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .paddingStart52(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (points.size >= 2) {
                Text(
                    text = points.last().label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Тепловая карта активности тренировок (16 недель × 7 дней).
 */
@Composable
fun ActivityHeatmapCalendar(
    days: List<HeatmapDay>,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return

    val weeks = days.chunked(7)
    val primary = MaterialTheme.colorScheme.primary

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(24.dp)
                    .height(112.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Пн", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Ср", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Пт", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Вс", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.width(6.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(112.dp)
            ) {
                val cols = weeks.size.coerceAtLeast(1)
                val rows = 7
                val gap = 3.dp.toPx()
                val cellW = ((size.width - gap * (cols - 1)) / cols).coerceAtLeast(4f)
                val cellH = ((size.height - gap * (rows - 1)) / rows).coerceAtLeast(4f)
                val cellSize = minOf(cellW, cellH)
                val corner = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())

                val totalGridW = cols * cellSize + (cols - 1) * gap
                val offsetX = (size.width - totalGridW) / 2f

                weeks.forEachIndexed { colIdx, week ->
                    week.forEachIndexed { rowIdx, day ->
                        val cellColor = when {
                            day.workoutsCount == 0 -> Color.White.copy(alpha = 0.06f)
                            day.completedSetsCount >= 18 || day.workoutsCount >= 2 -> primary
                            day.completedSetsCount >= 10 -> primary.copy(alpha = 0.68f)
                            else -> primary.copy(alpha = 0.38f)
                        }

                        drawRoundRect(
                            color = cellColor,
                            topLeft = Offset(
                                x = offsetX + colIdx * (cellSize + gap),
                                y = rowIdx * (cellSize + gap)
                            ),
                            size = Size(cellSize, cellSize),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Меньше",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            listOf(
                Color.White.copy(alpha = 0.08f),
                primary.copy(alpha = 0.38f),
                primary.copy(alpha = 0.68f),
                primary
            ).forEach { color ->
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = "Больше",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Распределение нагрузки по группам мышц.
 */
@Composable
fun MuscleDistributionBars(
    items: List<MuscleDistributionItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        EmptyChartPlaceholder("Завершите хотя бы одну тренировку", modifier)
        return
    }

    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val pct = (item.share * 100f).roundToInt()
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.muscle.labelRu,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.setsCount} подх. • $pct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.share.coerceIn(0.03f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(primary.copy(alpha = 0.7f), primary)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyChartPlaceholder(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun Modifier.paddingStart52(): Modifier = this.padding(start = 52.dp)

private fun formatAxisVal(value: Float): String = when {
    value >= 1000f -> "%.1fт".format(value / 1000f)
    value % 1f == 0f -> value.toInt().toString()
    else -> "%.1f".format(value)
}
