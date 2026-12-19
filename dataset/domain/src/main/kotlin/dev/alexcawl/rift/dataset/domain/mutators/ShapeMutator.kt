package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object ShapeMutator : Mutator<Shape> by choices(
    RectangleShape,
    RoundedCornerShape(24.dp),
    CircleShape,
)
