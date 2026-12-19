package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget

interface SceneMutator {
    context(scope: MutationScope)
    fun mutate(original: UiScene, targets: List<MutationTarget>, seed: Long, strength: Int): List<UiScene>
}
