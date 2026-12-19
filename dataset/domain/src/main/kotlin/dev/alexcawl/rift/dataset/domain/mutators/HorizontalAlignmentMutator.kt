package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object HorizontalAlignmentMutator : Mutator<Alignment.Horizontal> by choices(
    Alignment.Start,
    Alignment.CenterHorizontally,
    Alignment.End,
)
