package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object WidthMutator : Mutator<UiDimension> by choices(
    UiDimension.Fixed(96.dp),
    UiDimension.Fixed(160.dp),
    UiDimension.Fill,
)
