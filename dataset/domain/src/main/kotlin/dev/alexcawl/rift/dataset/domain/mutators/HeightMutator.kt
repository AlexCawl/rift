package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object HeightMutator : Mutator<UiDimension> by choices(
    Change.Size,
    "compact" to UiDimension.Fixed(64.dp),
    "tall" to UiDimension.Fixed(128.dp),
    "fill" to UiDimension.Fill,
)
