package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object HorizontalArrangementMutator : Mutator<Arrangement.Horizontal> by choices(
    Change.Layout,
    "start" to Arrangement.Start,
    "center" to Arrangement.Center,
    "spaced" to Arrangement.spacedBy(12.dp),
)
