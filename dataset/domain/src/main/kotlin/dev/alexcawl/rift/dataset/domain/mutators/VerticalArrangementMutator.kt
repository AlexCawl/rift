package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object VerticalArrangementMutator : Mutator<Arrangement.Vertical> by choices(
    Change.Layout,
    "top" to Arrangement.Top,
    "center" to Arrangement.Center,
    "spaced" to Arrangement.spacedBy(12.dp),
)
