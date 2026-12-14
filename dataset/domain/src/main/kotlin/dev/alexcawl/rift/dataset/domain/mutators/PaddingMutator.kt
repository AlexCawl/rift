package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object PaddingMutator : Mutator<PaddingValues?> by choices(
    Change.Layout,
    "small" to PaddingValues(8.dp),
    "large" to PaddingValues(16.dp),
)
