package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object IconAssetMutator : Mutator<Int> by choices(
    R.drawable.rift_star,
    R.drawable.rift_heart,
)
