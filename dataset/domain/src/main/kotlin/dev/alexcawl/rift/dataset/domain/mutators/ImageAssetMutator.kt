package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object ImageAssetMutator : Mutator<Int> by choices(
    Change.Content,
    "mountain" to R.drawable.rift_mountain,
    "coast" to R.drawable.rift_coast,
)
