package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object ColorMutator : Mutator<Color> by choices(Change.Color, "blue" to Color(0xFF2459A6), "red" to Color(0xFFAD2B38))
