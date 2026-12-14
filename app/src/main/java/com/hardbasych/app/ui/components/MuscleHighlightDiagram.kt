package com.hardbasych.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.ui.theme.MuscleSecondaryHighlight

private val SilhouetteBase = Color(0xFF263348)
private val SilhouetteOutline = Color(0xFF3A4B66)

/**
 * Векторная схема подсветки целевых и второстепенных мышц (спереди и сзади).
 * Реализована на чистом Compose Canvas без сторонних шейдеров и растровых ресурсов.
 */
@Composable
fun MuscleHighlightDiagram(
    primaryMuscle: MuscleGroup,
    secondaryMuscles: List<MuscleGroup>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MuscleSecondaryHighlight.copy(alpha = 0.48f)

    fun colorFor(muscle: MuscleGroup): Color = when {
        primaryMuscle == MuscleGroup.FULL_BODY -> primaryColor.copy(alpha = 0.78f)
        primaryMuscle == muscle -> primaryColor
        muscle in secondaryMuscles -> secondaryColor
        else -> SilhouetteBase
    }

    val cardioHighlight = primaryMuscle == MuscleGroup.CARDIO || MuscleGroup.CARDIO in secondaryMuscles

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier.size(width = 128.dp, height = 186.dp)) {
                    drawFrontSilhouette(
                        chest = colorFor(MuscleGroup.CHEST),
                        shoulders = colorFor(MuscleGroup.SHOULDERS),
                        biceps = colorFor(MuscleGroup.BICEPS),
                        forearms = colorFor(MuscleGroup.FOREARMS),
                        core = colorFor(MuscleGroup.CORE),
                        quads = colorFor(MuscleGroup.QUADS),
                        calves = colorFor(MuscleGroup.CALVES),
                        cardioGlow = if (cardioHighlight) primaryColor.copy(alpha = 0.25f) else null
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Спереди",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier.size(width = 128.dp, height = 186.dp)) {
                    drawBackSilhouette(
                        back = colorFor(MuscleGroup.BACK),
                        shoulders = colorFor(MuscleGroup.SHOULDERS),
                        triceps = colorFor(MuscleGroup.TRICEPS),
                        forearms = colorFor(MuscleGroup.FOREARMS),
                        glutes = colorFor(MuscleGroup.GLUTES),
                        hamstrings = colorFor(MuscleGroup.HAMSTRINGS),
                        calves = colorFor(MuscleGroup.CALVES)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Сзади",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = primaryColor, label = "Основная: ${primaryMuscle.labelRu}")
            if (secondaryMuscles.isNotEmpty()) {
                LegendDot(color = secondaryColor, label = "Второстепенные")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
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

private fun DrawScope.drawFrontSilhouette(
    chest: Color,
    shoulders: Color,
    biceps: Color,
    forearms: Color,
    core: Color,
    quads: Color,
    calves: Color,
    cardioGlow: Color?
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Head & neck
    drawCircle(color = SilhouetteOutline, radius = w * 0.11f, center = Offset(cx, h * 0.08f))
    drawRoundRect(
        color = SilhouetteOutline,
        topLeft = Offset(cx - w * 0.055f, h * 0.145f),
        size = Size(w * 0.11f, h * 0.045f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Cardio pulse halo on chest if cardio exercise
    if (cardioGlow != null) {
        drawCircle(
            color = cardioGlow,
            radius = w * 0.19f,
            center = Offset(cx, h * 0.28f)
        )
    }

    // Shoulders
    drawRoundRect(
        color = shoulders,
        topLeft = Offset(cx - w * 0.34f, h * 0.19f),
        size = Size(w * 0.13f, h * 0.10f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = shoulders,
        topLeft = Offset(cx + w * 0.21f, h * 0.19f),
        size = Size(w * 0.13f, h * 0.10f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Chest (left + right pecs)
    drawRoundRect(
        color = chest,
        topLeft = Offset(cx - w * 0.19f, h * 0.20f),
        size = Size(w * 0.175f, h * 0.12f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = chest,
        topLeft = Offset(cx + w * 0.015f, h * 0.20f),
        size = Size(w * 0.175f, h * 0.12f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Biceps
    drawRoundRect(
        color = biceps,
        topLeft = Offset(cx - w * 0.35f, h * 0.305f),
        size = Size(w * 0.11f, h * 0.13f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = biceps,
        topLeft = Offset(cx + w * 0.24f, h * 0.305f),
        size = Size(w * 0.11f, h * 0.13f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Forearms
    drawRoundRect(
        color = forearms,
        topLeft = Offset(cx - w * 0.37f, h * 0.45f),
        size = Size(w * 0.095f, h * 0.145f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = forearms,
        topLeft = Offset(cx + w * 0.275f, h * 0.45f),
        size = Size(w * 0.095f, h * 0.145f),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Core / Abs
    drawRoundRect(
        color = core,
        topLeft = Offset(cx - w * 0.15f, h * 0.335f),
        size = Size(w * 0.30f, h * 0.19f),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Quads
    drawRoundRect(
        color = quads,
        topLeft = Offset(cx - w * 0.19f, h * 0.545f),
        size = Size(w * 0.165f, h * 0.22f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = quads,
        topLeft = Offset(cx + w * 0.025f, h * 0.545f),
        size = Size(w * 0.165f, h * 0.22f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Lower legs / Calves
    drawRoundRect(
        color = calves,
        topLeft = Offset(cx - w * 0.175f, h * 0.785f),
        size = Size(w * 0.13f, h * 0.18f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = calves,
        topLeft = Offset(cx + w * 0.045f, h * 0.785f),
        size = Size(w * 0.13f, h * 0.18f),
        cornerRadius = CornerRadius(14f, 14f)
    )
}

private fun DrawScope.drawBackSilhouette(
    back: Color,
    shoulders: Color,
    triceps: Color,
    forearms: Color,
    glutes: Color,
    hamstrings: Color,
    calves: Color
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Head & neck
    drawCircle(color = SilhouetteOutline, radius = w * 0.11f, center = Offset(cx, h * 0.08f))
    drawRoundRect(
        color = SilhouetteOutline,
        topLeft = Offset(cx - w * 0.055f, h * 0.145f),
        size = Size(w * 0.11f, h * 0.045f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Rear shoulders
    drawRoundRect(
        color = shoulders,
        topLeft = Offset(cx - w * 0.34f, h * 0.19f),
        size = Size(w * 0.13f, h * 0.10f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = shoulders,
        topLeft = Offset(cx + w * 0.21f, h * 0.19f),
        size = Size(w * 0.13f, h * 0.10f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Upper & lower back (traps + lats + erectors)
    drawRoundRect(
        color = back,
        topLeft = Offset(cx - w * 0.195f, h * 0.195f),
        size = Size(w * 0.39f, h * 0.19f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = back,
        topLeft = Offset(cx - w * 0.14f, h * 0.395f),
        size = Size(w * 0.28f, h * 0.115f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Triceps
    drawRoundRect(
        color = triceps,
        topLeft = Offset(cx - w * 0.35f, h * 0.305f),
        size = Size(w * 0.11f, h * 0.13f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = triceps,
        topLeft = Offset(cx + w * 0.24f, h * 0.305f),
        size = Size(w * 0.11f, h * 0.13f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Forearms
    drawRoundRect(
        color = forearms,
        topLeft = Offset(cx - w * 0.37f, h * 0.45f),
        size = Size(w * 0.095f, h * 0.145f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = forearms,
        topLeft = Offset(cx + w * 0.275f, h * 0.45f),
        size = Size(w * 0.095f, h * 0.145f),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Glutes
    drawRoundRect(
        color = glutes,
        topLeft = Offset(cx - w * 0.195f, h * 0.525f),
        size = Size(w * 0.185f, h * 0.11f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = glutes,
        topLeft = Offset(cx + w * 0.01f, h * 0.525f),
        size = Size(w * 0.185f, h * 0.11f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Hamstrings
    drawRoundRect(
        color = hamstrings,
        topLeft = Offset(cx - w * 0.185f, h * 0.65f),
        size = Size(w * 0.16f, h * 0.125f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = hamstrings,
        topLeft = Offset(cx + w * 0.025f, h * 0.65f),
        size = Size(w * 0.16f, h * 0.125f),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Calves
    drawRoundRect(
        color = calves,
        topLeft = Offset(cx - w * 0.175f, h * 0.79f),
        size = Size(w * 0.135f, h * 0.175f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = calves,
        topLeft = Offset(cx + w * 0.04f, h * 0.79f),
        size = Size(w * 0.135f, h * 0.175f),
        cornerRadius = CornerRadius(16f, 16f)
    )
}
