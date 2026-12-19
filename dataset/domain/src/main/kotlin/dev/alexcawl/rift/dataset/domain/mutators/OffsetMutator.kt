package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object OffsetMutator : Mutator<Dp> by choices((-8).dp, 8.dp)
