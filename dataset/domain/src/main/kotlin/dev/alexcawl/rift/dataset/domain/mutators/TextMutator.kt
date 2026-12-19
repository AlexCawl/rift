package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object TextMutator : Mutator<String> by choices("Rift", "A longer title for this item")
