package com.hardbasych.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.GlassBorderSubtle
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.LocalBackdropPalette

private val GlassStrokeBrush = Brush.linearGradient(
    colors = listOf(GlassBorderLight, GlassBorderSubtle)
)

/**
 * Статичный тёмный градиентный фон (0 шейдеров, 0 рекомпозиций при скролле).
 */
@Composable
fun HardbasychBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalBackdropPalette.current
    val brush = remember(palette.top, palette.bottom) {
        Brush.verticalGradient(colors = listOf(palette.top, palette.bottom))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush),
        content = content
    )
}

/**
 * Лёгкая стеклянная карточка (Battery-First Glass UI):
 * полупрозрачный фон + тонкая градиентная обводка, 0 шейдеров.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HardbasychRadii.Card,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val palette = LocalBackdropPalette.current
    val bgColor = if (elevated) palette.glassSurfaceElevated else palette.glassSurface

    val baseModifier = modifier
        .clip(shape)
        .background(bgColor)
        .border(width = 1.dp, brush = GlassStrokeBrush, shape = shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Лёгкий стеклянный чип (14.dp).
 */
@Composable
fun GlassFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(HardbasychRadii.Chip) }
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val palette = LocalBackdropPalette.current

    val containerColor = if (selected) primary else palette.glassSurface
    val contentColor = if (selected) onPrimary else MaterialTheme.colorScheme.onSurface
    val border = if (selected) {
        BorderStroke(1.dp, primary)
    } else {
        BorderStroke(1.dp, GlassStrokeBrush)
    }

    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/**
 * Поле мгновенного поиска со скруглением 18.dp.
 */
@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(HardbasychRadii.Input) }
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val palette = LocalBackdropPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurfaceElevated)
            .border(width = 1.dp, brush = GlassStrokeBrush, shape = shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = hintColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
                cursorBrush = SolidColor(primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Очистить поиск",
                    tint = hintColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Компактный стеклянный бейдж для тегов (мышца, инвентарь, метрика).
 */
@Composable
fun GlassTagBadge(
    text: String,
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(10.dp) }
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = if (accent) primary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f)
    val textColor = if (accent) primary else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (accent) primary.copy(alpha = 0.35f) else GlassBorderSubtle

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
