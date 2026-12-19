package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.Arrangement
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object VerticalArrangementMutator : Mutator<Arrangement.Vertical> by choices(
    Arrangement.Top,
    Arrangement.Center,
    Arrangement.Bottom,
    Arrangement.SpaceBetween,
    Arrangement.SpaceAround,
    Arrangement.SpaceEvenly,
)
