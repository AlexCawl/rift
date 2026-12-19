package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object FontSizeMutator : Mutator<TextUnit> by choices(12.sp, 14.sp, 16.sp, 18.sp, 20.sp, 24.sp)
