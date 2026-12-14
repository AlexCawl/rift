package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object OffsetYMutator : Mutator<Dp> by choices(Change.Layout, "up" to (-8).dp, "down" to 8.dp)
