package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object AlphaMutator : Mutator<Float> by choices(Change.Color, "half" to 0.5f, "full" to 1f)
