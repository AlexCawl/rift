package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.Arrangement
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object HorizontalArrangementMutator : Mutator<Arrangement.Horizontal> by choices(
    Arrangement.Start,
    Arrangement.Center,
    Arrangement.End,
    Arrangement.SpaceBetween,
    Arrangement.SpaceAround,
    Arrangement.SpaceEvenly,
)
