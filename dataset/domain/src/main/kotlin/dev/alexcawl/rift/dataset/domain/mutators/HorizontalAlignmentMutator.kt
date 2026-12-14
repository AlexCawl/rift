package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object HorizontalAlignmentMutator : Mutator<Alignment.Horizontal> by choices(
    Change.Layout,
    "start" to Alignment.Start,
    "center" to Alignment.CenterHorizontally,
    "end" to Alignment.End,
)
