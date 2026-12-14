package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object CheckedMutator : Mutator<Boolean> by choices(Change.Content, "on" to true, "off" to false)
