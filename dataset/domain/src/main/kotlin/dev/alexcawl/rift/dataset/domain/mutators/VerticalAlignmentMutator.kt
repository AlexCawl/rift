package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object VerticalAlignmentMutator : Mutator<Alignment.Vertical> by choices(
    Change.Layout,
    "top" to Alignment.Top,
    "center" to Alignment.CenterVertically,
    "bottom" to Alignment.Bottom,
)
