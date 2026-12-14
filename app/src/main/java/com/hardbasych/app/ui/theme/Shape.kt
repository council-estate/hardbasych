package com.hardbasych.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object HardbasychRadii {
    val Card = 24.dp
    val Button = 20.dp
    val Fab = 22.dp
    val Input = 18.dp
    val Chip = 14.dp
}

val HardbasychShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(HardbasychRadii.Chip),
    medium = RoundedCornerShape(HardbasychRadii.Input),
    large = RoundedCornerShape(HardbasychRadii.Card),
    extraLarge = RoundedCornerShape(28.dp)
)
