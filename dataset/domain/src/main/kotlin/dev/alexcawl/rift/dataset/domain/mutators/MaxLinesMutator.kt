package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object MaxLinesMutator : Mutator<Int> by choices(
    1,
    2,
    Int.MAX_VALUE,
)
