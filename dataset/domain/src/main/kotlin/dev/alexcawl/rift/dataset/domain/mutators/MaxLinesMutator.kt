package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object MaxLinesMutator : Mutator<Int> by choices(
    Change.Content,
    "one" to 1,
    "two" to 2,
    "unlimited" to Int.MAX_VALUE,
)
