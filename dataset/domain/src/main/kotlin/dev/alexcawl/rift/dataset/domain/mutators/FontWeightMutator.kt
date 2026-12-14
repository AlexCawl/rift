package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.text.font.FontWeight
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object FontWeightMutator : Mutator<FontWeight> by choices(
    Change.Content,
    "normal" to FontWeight.Normal,
    "bold" to FontWeight.Bold,
)
