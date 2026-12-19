package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object ImageAssetMutator : Mutator<Int> by choices(
    R.drawable.rift_mountain,
    R.drawable.rift_coast,
)
