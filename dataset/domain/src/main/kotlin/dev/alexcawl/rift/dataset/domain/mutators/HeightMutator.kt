package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object HeightMutator : Mutator<UiDimension> by choices(
    UiDimension.Fixed(64.dp),
    UiDimension.Fixed(128.dp),
    UiDimension.Fill,
)
