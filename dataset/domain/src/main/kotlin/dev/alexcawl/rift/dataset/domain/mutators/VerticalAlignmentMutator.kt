package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object VerticalAlignmentMutator : Mutator<Alignment.Vertical> by choices(
    Alignment.Top,
    Alignment.CenterVertically,
    Alignment.Bottom,
)
