package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object AlphaMutator : Mutator<Float> by choices(0f, 0.5f, 1f)
