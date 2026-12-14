package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object AlignmentMutator : Mutator<Alignment> by choices(
    Change.Layout,
    "start" to Alignment.TopStart,
    "center" to Alignment.Center,
    "end" to Alignment.BottomEnd,
)
