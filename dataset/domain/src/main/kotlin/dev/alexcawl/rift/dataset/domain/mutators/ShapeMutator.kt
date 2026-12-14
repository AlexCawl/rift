package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object ShapeMutator : Mutator<Shape> by choices(
    Change.Shape,
    "rectangle" to RectangleShape,
    "rounded" to RoundedCornerShape(24.dp),
)
