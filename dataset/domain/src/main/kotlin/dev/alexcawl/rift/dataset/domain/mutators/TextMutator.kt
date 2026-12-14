package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object TextMutator : Mutator<String> by choices(Change.Content, "short" to "Rift", "long" to "A longer title for this item")
