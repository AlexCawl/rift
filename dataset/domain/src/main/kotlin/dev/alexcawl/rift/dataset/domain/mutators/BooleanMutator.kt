package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object BooleanMutator : Mutator<Boolean> by choices(false, true)
