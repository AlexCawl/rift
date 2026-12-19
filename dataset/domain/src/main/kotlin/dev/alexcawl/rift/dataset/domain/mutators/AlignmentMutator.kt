package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object AlignmentMutator : Mutator<Alignment> by choices(
    Alignment.TopStart,
    Alignment.TopCenter,
    Alignment.TopEnd,
    Alignment.CenterStart,
    Alignment.Center,
    Alignment.CenterEnd,
    Alignment.BottomStart,
    Alignment.BottomCenter,
    Alignment.BottomEnd,
)
