package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object WidthMutator : Mutator<UiDimension> by choices(
    Change.Size,
    "compact" to UiDimension.Fixed(96.dp),
    "wide" to UiDimension.Fixed(160.dp),
    "fill" to UiDimension.Fill,
)
