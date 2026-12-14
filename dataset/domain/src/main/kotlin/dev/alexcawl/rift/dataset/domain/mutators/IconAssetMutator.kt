package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object IconAssetMutator : Mutator<Int> by choices(
    Change.Content,
    "star" to R.drawable.rift_star,
    "heart" to R.drawable.rift_heart,
)
