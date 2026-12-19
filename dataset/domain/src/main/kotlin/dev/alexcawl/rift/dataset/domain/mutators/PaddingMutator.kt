package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object PaddingMutator : Mutator<PaddingValues?> by choices(
    PaddingValues(8.dp),
    PaddingValues(16.dp),
)
